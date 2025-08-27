package CommonUtilities;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.commons.lang.SystemUtils;

import org.gitlab4j.api.GitLabApiException;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.totem.qa.commons.utils.EmailUtility;
import com.totem.qa.commons.utils.ReadWriteConfig;


public class BaseClass {

	protected static final Logger log = LogManager.getLogger(BaseClass.class);
	private SoftAssert softAssert = new SoftAssert();
	EmailUtility emailUtility;
	ReadWriteConfig rwConf;

	static int firstJobId;
	public static String password = "";
	public static String token = "";

	public static String getEnvPropertyconfig(String key) throws IOException {
		Properties prop = new Properties();
		File file = new File("src/main/resources/config.properties");
		InputStream input = new FileInputStream(file);
		prop.load(input);
		return prop.getProperty(key);
	}

	@BeforeSuite(alwaysRun = true)
	public void initialSetup() throws GitLabApiException, IOException {
		log.info("initialSetup started");
		firstJobId = Utilities.getGitlabJobId();
		log.info("initialSetup completed");
	}

	@AfterSuite(alwaysRun = true)
	public void tearDown() throws Exception {

		log.info("Teardown");
		String osName = SystemUtils.OS_NAME;
		if (null != osName && osName.contains("Windows")) {
			log.info("Running from local System");
		} else {
			if (rwConf == null) {

				log.info("Read Write Config object is not initialized properly. Let's try to initialize and fetch value again.");
				rwConf = new ReadWriteConfig();
			}

			emailUtility = new EmailUtility(rwConf.getProperty("Host"), rwConf.getProperty("Port"), rwConf.getProperty("Email_DL"));
			Utilities.sendEmail(emailUtility, firstJobId);

		}
	}
}