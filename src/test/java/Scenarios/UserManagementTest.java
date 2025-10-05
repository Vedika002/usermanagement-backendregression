package Scenarios;
import CommonUtilities.BaseClass;
import com.google.gson.reflect.TypeToken;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.ITest;
import org.testng.annotations.*;
import CommonUtilities.ReadDataExcel;
import CommonUtilities.RestUtilities;

import java.io.*;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.json.JSONException;
import org.json.JSONObject;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.StandardCopyOption;

import org.testng.annotations.Listeners;
@Listeners(CommonUtilities.Listeners.class)
@Feature("UserManagementTest Test")
public class UserManagementTest extends BaseClass implements ITest {
    private ThreadLocal<String> testName = new ThreadLocal<>();
    RestUtilities rest = new RestUtilities();
    String API_URL,Test_Description,BaselineData,Parameter,TestName,API_Name,testStatus,ExpectedResponse,actualFilePath,expectedFilePath,responseTime,statusCode,requestBody,requestBodyFilePath;
    StringBuilder sb;
    LinkedHashMap<String, String> Param;
    protected static final Logger log = LogManager.getLogger(UserManagementTest.class);
    protected ReadDataExcel readData;
    PrintWriter pw;
    @Override
    public String getTestName() {
        return testName.get();
    }
    @BeforeTest
    public void fileSetUp(){
        try {
            String dir = System.getProperty("user.dir");
            File csvFile = new File(dir, "src/test/resources/TestData/UM_PerformanceResults.csv");
            pw = new PrintWriter(csvFile);
            sb = new StringBuilder();
            sb.append("Test Name,Test Description,API URL,Status Code,Response Time(in ms),Test Output\n");
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
    @BeforeClass
    public void beforeClass() throws FileNotFoundException {
        String currentDirectory = System.getProperty("user.dir");
        File excelFile = new File(currentDirectory, "src/test/resources/TestDataCI.xlsx");
        readData = new ReadDataExcel(excelFile.getAbsolutePath());
    }
    @BeforeMethod
    @Description("Starting the execution of Test case : {0}")
    public void setup(Method method, Object[] testData) {
        testName.set(method.getName() + ":" + testData[0]);
    }
    public LinkedHashMap<String, String> getParam(Map<String, String> map)
    {
        LinkedHashMap<String,String> ParamMap = new Gson().fromJson(map.get("Param"), new TypeToken<LinkedHashMap<String, Object>>(){}.getType());
        return ParamMap;
    }
    @Test(priority =0,dataProvider = "getAllUsers",description ="Fetch list of all users", enabled = true)
    @Description("Fetch list of all users")
    public void getAllUsers(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        log.info("Parameters: " + Param);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        String body=response.getBody().asString();
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);

        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)),StandardCharsets.UTF_8);;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }

        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("-----END OF TEST CASE------");
    }

    @DataProvider(name = "getAllUsers")
    public Object[][] getAllUsers() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","getAllUsers");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getRoleOfUser",description ="Fetch role of user", enabled = true)
    @Description("Fetch role of user")
    public void getRoleOfUser(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        log.info("Parameters: " + Param);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        String body=response.getBody().asString();
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);

        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }

        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("-----END OF TEST CASE------");
    }
    @DataProvider(name="getRoleOfUser")
    public Object[][] getRoleOfUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getRoleOfUser");
        return arrayObject;
    }

    @Test(priority =0,dataProvider = "getApprovers",description ="Fetch list of approvers", enabled = true)
    @Description("Fetch list of approvers")
    public void getApprovers(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        String body=response.getBody().asString();

        Assert.assertTrue(response.getStatusCode()==200);
        log.info("Response Status Code: " + statusCode);
        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");

        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("----END OF TEST CASE-----");
    }
    @DataProvider(name="getApprovers")
    public Object[][] getApprovers() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getApprovers");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getPermissionTypes",description ="Fetch types of permission user has", enabled = true)
    @Description("Fetch types of permission user has")
    public void getPermissionTypes(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);

        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime=String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("----END OF TEST CASE------");
    }
    @DataProvider(name="getPermissionTypes")
    public Object[][] getPermissionTypes() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getPermissionTypes");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getClientOffices",description ="Fetch list of client offices", enabled = true)
    @Description("Fetch list of client offices")
    public void getClientOffices(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);

        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime=String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("----END OF TEST CASE------");
    }
    @DataProvider(name="getClientOffices")
    public Object[][] getClientOffices() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getClientOffices");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getPermissions",description ="Download individual user details", enabled = true)
    @Description("Download individual user details")
    public void getPermissions(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);
        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
    }
    @DataProvider(name="getPermissions")
    public Object[][] getPermissions() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getPermissions");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getPermissionedProductUser",description ="Fetch permission to include category", enabled = true)
    @Description("Fetch permission to include category")
    public void getPermissionedProductUser(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("------STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);
        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("-----END OF TEST CASE------");
    }
    @DataProvider(name="getPermissionedProductUser")
    public Object[][] getPermissionedProductUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getPermissionedProductUser");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getPermissionedServicesOfProductOfClient",description ="Fetch permission to view product along with service detail", enabled = true)
    @Description("Fetch permission to view product along with service detail")
    public void getPermissionedServicesOfProductOfClient(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);

        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("----END OF TEST CASE----");
    }
    @DataProvider(name="getPermissionedServicesOfProductOfClient")
    public Object[][] getPermissionedServicesOfProductOfClient() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getPermissionedServicesOfProductOfClient");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getPermissionedProductClient",description ="Fetch permission to view client products", enabled = true)
    @Description("Fetch permission to view client products")
    public void getPermissionedProductClient(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);

        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);

        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("------END OF TEST CASE-----");
    }
    @DataProvider(name="getPermissionedProductClient")
    public Object[][] getPermissionedProductClient() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getPermissionedProductClient");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getUsertypes",description ="Fetch usertype list", enabled = true)
    @Description("Fetch usertype list")
    public void getUsertypes(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);
        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }

        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("-----END OF TEST CASE-------");
    }
    @DataProvider(name="getUsertypes")
    public Object[][] getUsertypes() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getUsertypes");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getClientOfUser",description ="Fetch id and name of client", enabled = true)
    @Description("Fetch id and name of client")
    public void getClientOfUser(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);

        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);

        expectedFilePath=ExpectedResponse;
        String normalizedPath = ExpectedResponse.replace("\\", "/");
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(normalizedPath)));
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        if(Parameter.equalsIgnoreCase("No"))
        {
            response=rest.getResponse(API_URL,actualFilePath);
        }
        else
        {
            response=rest.getResponseWithParameter(API_URL,Param,actualFilePath);
        }
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        compareBaselineAndActualResponse(body,expectedResponseContent);
        log.info("-----END OF TEST CASE-----");
    }
    @DataProvider(name="getClientOfUser")
    public Object[][] getClientOfUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getClientOfUser");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "getDownloadAllUserInformation",description ="Download all user details",enabled=true)
    @Description("Download all user details")
    public void getDownloadAllUserInformation(String testcaseName,Map<String, String> map ) throws IOException, JSONException, URISyntaxException {
        log.info("----STARTING TEST CASE-----");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponse(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);

        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        InputStream downloadedFileStream = response.asInputStream();
        Files.copy(downloadedFileStream, Paths.get(actualFilePath), StandardCopyOption.REPLACE_EXISTING);

        File downloadedFile = new File(actualFilePath);
        Assert.assertTrue(downloadedFile.exists(), "Downloaded file does not exist");

        Path expectedPath = Paths.get(ExpectedResponse.replace("\\", File.separator).replace("/", File.separator));
        compareBaselineAndActualFile(actualFilePath, expectedPath.toString());
        log.info("File downloaded successfully: " + actualFilePath);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        log.info("-----END OF TEST CASE-----");
    }
    @DataProvider(name = "getDownloadAllUserInformation")
    public Object[][] getDownloadAllUserInformation() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","getDownloadAllUserInformation");
        return arrayObject;
    }

    @Test(priority =0,dataProvider = "getUserGuide",description ="Download user guide", enabled = true)
    @Description("Download user guide")
    public void getUserGuide(String testcaseName,Map<String, String> map) throws IOException, JSONException {
        log.info("-----STARTING TEST CASE------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        BaselineData=map.get("BaselineData");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        response=rest.getAPIResponsewithNoParam(API_URL,Param);
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        String body=response.getBody().asString();
        Assert.assertTrue(response.getStatusCode()==200);
        actualFilePath = new File("src/test/resources/TestData/getUserManagementData", API_Name + "_Actual.txt")
                .getPath();
        InputStream downloadedFileStream = response.asInputStream();
        Files.copy(downloadedFileStream, Paths.get(actualFilePath), StandardCopyOption.REPLACE_EXISTING);

        File downloadedFile = new File(actualFilePath);
        Assert.assertTrue(downloadedFile.exists(), "Downloaded file does not exist");

        Path expectedPath = Paths.get(ExpectedResponse.replace("\\", File.separator).replace("/", File.separator));
        compareBaselineAndActualFile(actualFilePath, expectedPath.toString());
        log.info("File downloaded successfully: " + actualFilePath);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        log.info("-----END OF TEST CASE-----");
    }
    @DataProvider(name="getUserGuide")
    public Object[][] getUserGuide() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement", "getUserGuide");
        return arrayObject;
    }

    @DataProvider(name = "postUpdateUser")
    public Object[][] postUpdateUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","postUpdateUser");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "postCreateUser",description ="Create user",enabled=true)
    @Description("Create user")
    public void postCreateUser(String testcaseName,Map<String, String> map ) throws IOException, JSONException {
        log.info("-------STARTING TEST CASE-------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        requestBody=map.get("RequestBody");
        String normalizedPath = requestBody.replace("\\", "/");
        requestBodyFilePath=new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        response=rest.genericAPIResponse(API_URL,Param,requestBodyFilePath);
        String body=response.getBody().asString();
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");

        if(body.contains("User created successfully")) {
            log.info("Response is valid");
            Assert.assertTrue(true, "Response is valid");
        }
        if (body.contains("already exists") && body.contains("duplicate cannot be created")) {
            log.info("Duplicate user ");
            Assert.assertTrue(body.contains("already exists") && body.contains("duplicate cannot be created"), "Duplicate user error message is missing");
        }
        log.info("-----------END OF TEST CASE--------");
    }
    @DataProvider(name = "postCreateUser")
    public Object[][] postCreateUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","postCreateUser");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "postUpdateUser",description ="Update user details",enabled=true)
    @Description("Update user details")
    public void postUpdateUser(String testcaseName,Map<String, String> map ) throws IOException, JSONException {
        log.info("------STARTING TEST CASE------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description: "+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        requestBody=map.get("RequestBody");
        String normalizedPath = requestBody.replace("\\", "/");
        requestBodyFilePath=new String(Files.readAllBytes(Paths.get(normalizedPath)));;
        response=rest.genericAPIResponse(API_URL,Param,requestBodyFilePath);
        String body=response.getBody().asString();
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");

        if(body.contains("User Details updated")) {
            log.info("Response is valid");
            Assert.assertTrue(true, "Response is valid");
        }
        if (body.contains("already exists") && body.contains("duplicate cannot be created")) {
            log.info("Duplicate user error message is present");
            Assert.assertTrue(body.contains("already exists") && body.contains("duplicate cannot be created"), "Duplicate user error message is missing");
        }
        log.info("-------END OF TEST CASE--------");
    }
    @Test(priority =0,dataProvider = "postDeactivateUser",description ="Deactivate user",enabled=true)
    @Description("Deactivate user")
    public void postDeactivateUser(String testcaseName,Map<String, String> map ) throws IOException, JSONException {
        log.info("----------STARTING TEST CASE-----------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        requestBody=map.get("RequestBody");
        response=rest.genericAPIResponse(API_URL,Param,requestBody);
        String body=response.getBody().asString();
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        if(body.contains("Records Updated")) {
            log.info("Response is valid");
            Assert.assertTrue(true, "Response is valid");
        }
        log.info("-----------END OF TEST CASE--------");
    }
    @DataProvider(name = "postDeactivateUser")
    public Object[][] postDeactivateUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","postDeactivateUser");
        return arrayObject;
    }

    @Test(priority =0,dataProvider = "postUnexpireUser",description ="Unexpire user",enabled=true)
    @Description("Unexpire user")
    public void postUnexpireUser(String testcaseName,Map<String, String> map ) throws IOException, JSONException {
        log.info("----------STARTING TEST CASE-----------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        requestBody=map.get("RequestBody");
        response=rest.genericAPIResponse(API_URL,Param,requestBody);
        String body=response.getBody().asString();
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        if(body.contains("Records Updated")) {
            log.info("Response is valid");
            Assert.assertTrue(true, "Response is valid");
        }
        log.info("-----------END OF TEST CASE--------");
    }
    @DataProvider(name = "postUnexpireUser")
    public Object[][] postUnexpireUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","postUnexpireUser");
        return arrayObject;
    }
    @Test(priority =0,dataProvider = "postUnlockUser",description ="Unlock user",enabled=true)
    @Description("Unlock user")
    public void postUnlockUser(String testcaseName,Map<String, String> map ) throws IOException, JSONException {
        log.info("------STARTING TEST CASE--------");
        Response response = null;
        log.info("Test Case Name: " + testcaseName);
        API_URL=map.get("API_URL");
        Test_Description =map.get("Test_Description");
        log.info("Test Description :"+ Test_Description);
        BaselineData=map.get("BaselineData");
        Parameter=map.get("Parameters");
        TestName=map.get("TestName");
        API_Name=map.get("API_Name");
        ExpectedResponse=map.get("ExpectedResponse");
        Param=getParam(map);
        requestBody=map.get("RequestBody");
        response=rest.genericAPIResponse(API_URL,Param,requestBody);
        String body=response.getBody().asString();
        statusCode= String.valueOf(response.getStatusCode());
        log.info("Response Status Code: " + statusCode);
        Assert.assertTrue(response.getStatusCode()==200);
        responseTime= String.valueOf(response.getTimeIn(TimeUnit.MILLISECONDS));
        log.info("Response Time: " + responseTime + " ms");
        if(body.contains("Records Updated")) {
            log.info("Response is valid");
            Assert.assertTrue(true, "Response is valid");
        }
        log.info("------END OF TEST CASE-----");
    }
    @DataProvider(name = "postUnlockUser")
    public Object[][] postUnlockUser() {
        Object[][] arrayObject = readData.readObjectArray("UserManagement","postUnlockUser");
        return arrayObject;
    }
    public void compareBaselineAndActualResponse(String body, String expectedResponseContent) throws IOException, JSONException{
        if(expectedResponseContent==""||expectedResponseContent==null){
            testStatus ="API Response is valid";
            sb.append(TestName+","+Test_Description+","+API_URL+rest.convertMapToParamString(Param)+","+statusCode+","+responseTime+","+testStatus+"\n");
        }
        else if (!body.equals(expectedResponseContent)){
            sb.append(TestName+","+Test_Description+","+API_URL+rest.convertMapToParamString(Param)+","+statusCode+","+responseTime+","+testStatus+"\n");
            Assert.fail("API Response doesnot match with Baseline");
        }
        else{
            testStatus ="API Response matches with Baseline";
            log.info(testStatus);
            sb.append(TestName+","+Test_Description+","+API_URL+rest.convertMapToParamString(Param)+","+statusCode+","+responseTime+","+testStatus+"\n");
        }
    }
    public void compareBaselineAndActualFile(String actualFilePath, String expectedFilePath) throws IOException {
        byte[] actualFileContent = Files.readAllBytes(Paths.get(actualFilePath));
        byte[] expectedFileContent = Files.readAllBytes(Paths.get(expectedFilePath));
        if (!Arrays.equals(actualFileContent, expectedFileContent)) {
            log.error("File content does not match.");
            Assert.fail("Downloaded file does not match the baseline file.");
        } else {
            log.info("File content matches successfully.");
        }
    }
    public void verifyUserDetailsFromIdWithExpectedFile(JSONObject matchedUser, JSONObject matchedExpectedUser) throws IOException, JSONException {
        for(int j=0; j< matchedUser.length(); j++)
        {
            String key = matchedUser.names().getString(j);
            System.out.println("Key: " + key + ", Value: " + matchedUser.get(key));
            String expectedResponseContent = new String(Files.readAllBytes(Paths.get(ExpectedResponse)));
            if( matchedExpectedUser.has(key) && matchedExpectedUser.get(key).equals(matchedUser.get(key))) {
                System.out.println(" matches with Expected Response...........");
            } else {
                System.out.println( " does not match with Expected Response.........");
            }

        }
        String expectedResponseContent = new String(Files.readAllBytes(Paths.get(ExpectedResponse)));
        String matchedUserString = matchedUser.toString();
        if(expectedResponseContent.equals(matchedUserString)) {
            System.out.println("User details match the expected baseline.");
        } else {
            System.out.println("User details do not match the expected baseline.");
        }
    }
    @AfterTest
    @Description("Writing the output to CSV file and closing all connections")
    public void afterSteps()
    {
        pw.write(sb.toString());
        pw.println(sb.toString());
        pw.flush();
        pw.close();
    }
}



