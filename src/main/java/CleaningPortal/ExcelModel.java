package CleaningPortal;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ExcelModel
{
    private String TestMethod;
    private String TestName;
    private String Test_Description;
    private String API_Name	;
    private String API_URL;
    private String BaselineData;

    public LinkedHashMap<String, String> getParam(Map<String, String> map)
    {
        LinkedHashMap<String,String> ParamMap = new Gson().fromJson(map.get("Param"), new TypeToken<LinkedHashMap<String, String>>(){}.getType());
        return ParamMap;
    }

    public void setParam(String param) {
        Param = param;
    }

    private String Param;

    public String getParameter() {
        return Parameter;
    }

    public void setParameter(String parameter) {
        Parameter = parameter;
    }

    private String Parameter;

    public String getTestMethod() {
        return TestMethod;
    }

    public void setTestMethod(String testMethod) {
        TestMethod = testMethod;
    }

    public String getTestName() {
        return TestName;
    }

    public void setTestName(String testName) {
        TestName = testName;
    }

    public String getTest_Description() {
        return Test_Description;
    }

    public void setTest_Description(String test_Description) {
        Test_Description = test_Description;
    }

    public String getAPI_Name() {
        return API_Name;
    }

    public void setAPI_Name(String API_Name) {
        this.API_Name = API_Name;
    }

    public String getAPI_URL() {
        return API_URL;
    }

    public void setAPI_URL(String API_URL) {
        this.API_URL = API_URL;
    }

    public String getBaselineData() {
        return BaselineData;
    }

    public void setBaselineData(String baselineData) {
        BaselineData = baselineData;
    }



}
