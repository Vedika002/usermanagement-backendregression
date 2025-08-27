package CommonUtilities;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;

//import org.skyscreamer.jsonassert.JSONAssert;
import com.totem.qa.commons.utils.EmailUtility;
import org.skyscreamer.jsonassert.JSONCompare;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.skyscreamer.jsonassert.JSONCompareResult;
import org.testng.asserts.SoftAssert;
import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.GitLabApiException;
import org.gitlab4j.api.models.Job;
//import org.apache.commons.lang.SystemUtils;
import org.apache.commons.lang3.SystemUtils;
//import junit.framework.Assert;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.qameta.allure.Step;

public class Utilities
{
	protected static final Logger log = LogManager.getLogger(Utilities.class);
	private SoftAssert softAssert = new SoftAssert();
	Listeners listener;
    public static String getEnvPropertyconfig(String key) throws IOException {
        Properties prop = new Properties();
        File file = new File("src/main/resources/config.properties");
        InputStream input = new FileInputStream(file);
        prop.load(input);
        return prop.getProperty(key);
    }

    public void initialSetup(String testname,String description)
    {
        Date now = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        String time = dateFormat.format(now);
        String actualFolder="src/test/resources/BaselineData/"+testname+"/";
        String workingfolder ="src/test/resources/TestData/"+testname+"/";
        String htmlpath = new File(workingfolder+testname)+testname+".html";
        
        
        File workingDirectory = new File(workingfolder);
        
        if(!workingDirectory.exists())
        {
            workingDirectory.mkdirs();
        }
    }
    
    @Step("- Comparing the Baseline response against the API Response")
    public  boolean compareFilesJSON(String firstFile, String secondFile)
            throws Exception {

    	File actualFile = new File(firstFile);
    	File expectedFile = new File(secondFile);
    	
    	String actualJson = FileUtils.readFileToString(actualFile);
    	String expectedJson = FileUtils.readFileToString(expectedFile);

    	JSONCompareResult result = JSONCompare.compareJSON(actualJson,expectedJson, JSONCompareMode.STRICT);
    	

         if (result.failed())
        	 return false;
         
         else
        	 
        	 return true;

    }
    
    
    @Step("- Comparing the Baseline response against the API Response")
    public  boolean compareFiles(String firstFile, String secondFile)
            throws Exception {

        Scanner x = new Scanner(new File(firstFile));
        List<String> list1 = getScannerList(x);

        x = new Scanner(new File(secondFile));
        List<String> list2 = getScannerList(x);

        x.close();

        List<String> first=listExtras(list1, new ArrayList<String>(list2));
        List<String> second=listExtras(list2,list1);
        boolean flag=true;
        if(first.size()>0||second.size()>0)
        {
          
            flag= false;
        }
        else{
            
           	flag= true;
            }
        return flag;   
        
    }

    public static List<String> listExtras(List<String> list1,List<String> list2) throws Exception {
        list2.removeAll(list1);
        return list2;
    }

    public static List<String> getScannerList(Scanner sc) throws Exception {

        List<String> scannerList = new ArrayList<String>();

        while (sc.hasNext())
            scannerList.add(sc.nextLine());

        return scannerList;
    }

    public static void printLnList(List<String> list) {
    	log.info("API Response : \n");
        for (String string : list)
            System.out.println(string);
    }

    public static void sendEmail(EmailUtility emailUtility, int jobId) throws Exception {
        int failCount = Listeners.failCount;
        int skipCount = Listeners.skipCount;
        int successCount = Listeners.successCount;
        int totalCount = failCount + skipCount + successCount;
        log.info("Job Id in sendEmail: " + jobId);
        log.info("Total Count: " +totalCount);
        emailUtility.sendEmailToRecipient(successCount, failCount, skipCount, totalCount, jobId);

    }



    public static int getGitlabJobId() throws GitLabApiException, IOException {
		log.info("Method getGitlabJobId started");
		String osName = SystemUtils.OS_NAME;

        log.info("Osname" + osName);
		int firstJobId = 0;
		Job firstJob;
		if (null != osName && osName.contains("Windows")) {
			log.info("Running from local System");
		} else {
            for (Map.Entry<String, String> entry : System.getenv().entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }
            String currentDirectory = System.getProperty("user.dir");

            File currentDir = new File(System.getProperty("user.dir")); // Current directory
            String[] files = currentDir.list();


            log.info("Running on Gitlab server: " +getEnvPropertyconfig("gitlab_servername"));
			GitLabApi gitLabApi = new GitLabApi(getEnvPropertyconfig("gitlab_servername"),
                    System.getenv("GITLAB_PERSONAL_ACCESS_TOKEN"));
            System.out.println("Gitlab Server Name: " + getEnvPropertyconfig("gitlab_servername") +
                    " Gitlab Personal Access Token: " + System.getenv("GITLAB_PERSONAL_ACCESS_TOKEN"));

			List<Job> jobs = gitLabApi.getJobApi().getJobs(getEnvPropertyconfig("git_projectId"));

			if (!jobs.isEmpty()) {

				firstJob = jobs.get(0);

				firstJobId = firstJob.getId();
			}
			log.info("Running Pipeline Job ID is : " + firstJobId);

			gitLabApi.close();

		}
		return firstJobId;
		
	}
 

}
