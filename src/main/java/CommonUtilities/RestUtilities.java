package CommonUtilities;
import io.restassured.RestAssured;
import io.restassured.config.EncoderConfig;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import io.qameta.allure.Step;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import static io.restassured.RestAssured.given;

public class RestUtilities {

    public static Response response;
    Utilities util = new Utilities();
    protected static final Logger log = LogManager.getLogger(RestUtilities.class);

 @Step("Fetching the Access token for API")
 public String getToken(){
     RestAssured.baseURI = "https://spglobal.okta.com/oauth2/default/v1/token";
     Response response = RestAssured
             .given()
             .header("accept", "application/json")
             .header("authorization", "Basic MG9haW5iZ3BxbDNVM3dkanU1ZDc6dkl0VnhPMm11VkE0dXI1ejBpbmFybTBjR215RDZjd2NOYkhTT3gwaVhlQlRkREpHeTJ1ZGk1Y2V3N1BhSDV5eQ==")
             .header("cache-control", "no-cache")
             .header("content-type", "application/x-www-form-urlencoded")
             .header("Cookie", "DT=DI1tvXW0bgfSB-6ipXk_T01cw; JSESSIONID=A8CBDADA7A6C6116CD9F926C329126DA")
             .formParam("grant_type", "client_credentials")
             .formParam("scope", "Totem")
             .post();

     String token = response.jsonPath().getString("access_token");

     return token;
 }

 @Step ("- Fetching the Response of API : {0}. Output file is generated at path : {1}")

    public Response getResponse(String apiUrl, String path) throws IOException {
        RestAssured.baseURI=apiUrl;
        String expectedCode="200";
     Response response = given().header("Authorization", "Bearer " + getToken()) // Include the access token in the header
             .get();

     String actualCode = String.valueOf(response.getStatusCode());
     log.info("Status code: " +actualCode);
     if(expectedCode.equalsIgnoreCase(actualCode))
        {
            
        	try (PrintStream out = new PrintStream(new FileOutputStream(path))) {

        //		out.print(RestAssured.given().header("Authorization", "Bearer " + token).get().getBody().prettyPrint());
        		out.print(response.getBody().asString());
        	
            }
            return response;
        }
        else{
            Assert.fail("API is down");
            return null;
        }
    }

@Step ("- Fetching the Response of API : {0}. Output file is generated at path : {2}") 

    public Response getResponseWithParameter(String apiUrl, HashMap<String,String> param, String path) throws IOException {
    RestAssured.baseURI = apiUrl;
    String expectedCode = "200";
    String actualCode = String.valueOf(RestAssured.given().header("Connection", "close").params(param).when().get().getStatusCode());
    if (expectedCode.equalsIgnoreCase(actualCode)) {
        try (PrintStream out = new PrintStream(new FileOutputStream(path))) {
            out.print(RestAssured.given().params(param).header("Connection", "close").when().get().getBody().asString());
        }
        return RestAssured.given().header("Connection", "close").params(param).when().get();
    } else {
        Assert.fail("API is down");
        return null;
    }

}
@Step("- Fetching the Response of API : {0}")
public Response getAPIResponse(String apiUrl, HashMap<String,String> param) throws IOException
{
  RestAssured.baseURI=apiUrl;
  String expectedCode="200";
  Response response= RestAssured.given().header("Cache-Control","no-store").params(param).when().get();
  String actualCode= String.valueOf(response.getStatusCode());
    if(expectedCode.equalsIgnoreCase(actualCode))
    {
        return response;
    }
    else{
    	Assert.fail("API is down");
        return null;
    }
}
    @Step("- Fetching the Response of API : {0}")
    public Response getAPIResponsewithNoParam(String apiUrl, HashMap<String,String> param) throws IOException
    {
        RestAssured.baseURI=apiUrl;
        String expectedCode="200";
        String token =getToken();

        Response response= RestAssured.given().header("Authorization", "Bearer " + token).get(apiUrl);
        String actualCode= String.valueOf(response.getStatusCode());
        if(expectedCode.equalsIgnoreCase(actualCode))
        {
            return response;
        }
        else{
            Assert.fail("API is down");
            return null;
        }
    }

    @Step("- Fetching the Response of API : {0}")
    public Response getAPIResponsewithNoParameter(String apiUrl) throws IOException
    {
        RestAssured.baseURI=apiUrl;
        String expectedCode="200";
        String token =getToken();
        Response response= given().header("Authorization", "Bearer " + token).get();
        String actualCode= String.valueOf(response.getStatusCode());
        log.info("Status code: " +actualCode);
        log.info("Response " + response.getBody().asString());
        if(expectedCode.equalsIgnoreCase(actualCode))
        {
            return response;
        }
        else{
            Assert.fail("API is down");
            return null;
        }

    }
    @Step("- Fetching the Response of API : {0}")
    public Response getAPIResponseWithToken(String apiUrl, HashMap<String,String> param) throws IOException
    {
        RestAssured.baseURI=apiUrl;
        String expectedCode="200";
        Response response= RestAssured.given().header("Authorization", "Bearer " + getToken()).header("Connection","close").header("Cache-Control","no-store").params(param).when().get();
        String actualCode= String.valueOf(response.getStatusCode());

        if(expectedCode.equalsIgnoreCase(actualCode))
        {
            return response;
        }
        else{
            Assert.fail("API is down");
            return null;
        }

    }

@Step("- Fetching the Response of API : {0}")
public Response getPostAPIResponse(String apiUrl, HashMap<String,String> param) throws IOException
{
    RestAssured.baseURI=apiUrl;
    int expectedCode=200;
    Response response = given().header("Authorization", "Bearer " + getToken()).header("content-type", "application/json").body(param).when().post(apiUrl);
    int actualCode = response.getStatusCode();
    if(expectedCode ==actualCode)
    {
        log.info("API Response: \n");
        System.out.println(response.getBody().asString());
        return response;
    }
    else{
        Assert.fail("API is down");
        return null;
    }
}
@Step("- Fetching the Response of API : {0}")
    public Response getPostAPIResponseWithNoParam(String apiUrl, HashMap<String,String> param) throws IOException
    {
        RestAssured.baseURI=apiUrl;
        int expectedCode=200;
        Response response = RestAssured.given().header("Authorization", "Bearer " + getToken()).header("content-type", "application/json").when().post(apiUrl);
        log.info("Response: " + response.getBody().asString());
        int actualCode = response.getStatusCode();
        if(expectedCode ==actualCode)
        {
            log.info("API Response: \n");
            System.out.println(response.getBody().asString());
            return response;
        }
        else{
            Assert.fail("API is down");
            return null;
        }
    }

@Step("- Fetching the Response of API : {0}")
public Response getPostAPIResponseWithQueryParams(String apiUrl, HashMap<String,String> param) throws IOException
{
    RestAssured.baseURI=apiUrl;
    int expectedCode=200;
    Response response= RestAssured.given().header("Authorization", "Bearer " + getToken()).queryParams(param).when().post(apiUrl);
    int actualCode = response.getStatusCode();
    if(expectedCode ==actualCode)
    {
        log.info("API Response: \n");
        System.out.println(response.getBody().asString());
        return response;
    }
    else{
    	Assert.fail("API is down");
        return null;
    }
}
@Step("- Fetching the Response of API : {0}")
public Response genericAPIResponse(String apiUrl, HashMap<String,String> param, String requestBody) throws IOException
{
	log.info("Post API Response");
    RestAssured.baseURI=apiUrl;
    int expectedCode=200;
     log.info(param.toString());
     RequestSpecification request = RestAssured.given().header("Authorization", "Bearer " + getToken());
        response = RestAssured.given().header("Content-Type", "application/json")
                .accept("application/json")
                .body(requestBody)
                .post(apiUrl)
                .then()
                .statusCode(200)
                .extract()
                .response();

     for(Map.Entry<String,String> m : param.entrySet()){
         request.multiPart(m.getKey(),m.getValue());
  }

     int actualCode = response.getStatusCode();
    log.info("API status Code: " + actualCode);
    if(expectedCode ==actualCode)
    {
        return response;
    }
    else{
    	Assert.fail("API is down");
        return null;
    }

}
 
private EncoderConfig encoderConfig() {
	// TODO Auto-generated method stub
	return null;
}

@Step("Uploading the Evaluator File ")
public Response getPostResponseWithFileUpload(Map<String,String> map) throws IOException{
	 String TestMethod=map.get("TestMethod");
    String TestName=map.get("TestName");
    String Test_Description=map.get("Test_Description");
    String API_Name	=map.get("API_Name");
    String API_URL=map.get("API_URL");
    String Asset=map.get("Asset");
    String Service =map.get("Service");
    String Service_Frequency=map.get("ServiceFrequency");
    String asof = map.get("AsOf");
    String UserName =map.get("UserName");
    String FilePath =map.get("FilePath");
    String Parameter=map.get("Parameters");
    String ExpectedResponse =map.get("ExpectedResponse");
    log.info("Uploading the Evaluator Decisions for " + Asset +" "+ Service + " for Valuation Date " + asof );
	 Response response = RestAssured.given().header("Authorization", "Bearer " + getToken()).contentType("multipart/form-data").multiPart("asset",Asset).multiPart("service",Service).multiPart("serviceFrequency",Service_Frequency).multiPart("asof",asof).multiPart("username", UserName).multiPart("FILE", new File(FilePath))
				 .when().post(API_URL).then().statusCode(200).extract().response();
	 
	 return response;
}


    public String convertMapToParamString(LinkedHashMap<String,String> param)
    {
        if(param!=null)
        {
            String paramString="?";
            int size=param.size();
            int i=0;
            for(String key:param.keySet())
            {
                i++;
                paramString=paramString+key+"="+param.get(key);
                if(i!=size)
                {
                    paramString=paramString+"&";
                }
            }
            return paramString;
        }
        else{
            return "";
        }

    }
    
    public static void setBasePath(String basePathTerm){
        RestAssured.basePath = basePathTerm;
    }

}
