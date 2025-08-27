package CommonUtilities;

import java.lang.reflect.Method;

import org.testng.*;

public class Listeners implements ITestListener {

	public static int successCount=0;
	public static int failCount=0;
	public static int skipCount=0;


    // This belongs to ITestListener and will execute before starting of Test set/batch

    public void onStart(ITestContext arg0) {

        Reporter.log("****************************\t" +  "Starting the execution of Test: " + arg0.getName() +"\t****************************", true);

    }

    // This belongs to ITestListener and will execute, once the Test set/batch is finished

    public void onFinish(ITestContext arg0) {

        Reporter.log("*****************************\t" + "Completed executing test " + arg0.getName() + "\t*****************************", true);

    }

    // This belongs to ITestListener and will execute only when the test is pass

    public void onTestSuccess(ITestResult arg0) {

        // This is calling the printTestResults method
    	successCount++;
        printTestResults(arg0);

    }

    // This belongs to ITestListener and will execute only on the event of fail test

    public void onTestFailure(ITestResult arg0) {

        // This is calling the printTestResults method
    	failCount++;
        printTestResults(arg0);

    }

    // This belongs to ITestListener and will execute before the main test start (@Test)

    public void onTestStart(ITestResult arg0) {

        System.out.println("********************************\t Starting Test: "
                + arg0.getName() +  "\t********************************" );

    }

    // This belongs to ITestListener and will execute only if any of the main test(@Test) get skipped

    public void onTestSkipped(ITestResult arg0) {
    	skipCount++;
        printTestResults(arg0);

    }

    public void onTestFailedButWithinSuccessPercentage(ITestResult arg0) {

    }

    // This is the method which will be executed in case of test pass or fail
    // This will provide the information on the test

    private void printTestResults(ITestResult result) {

       // Reporter.log("Test Method resides in " + result.getTestClass().getName(), true);

        if (result.getParameters().length != 0) {

            String params = null;

            for (Object parameter : result.getParameters()) {

                params += parameter.toString() + ",";

            }

           // Reporter.log("Test Method had the following parameters : " + params, true);

        }

        String status = null;

        switch (result.getStatus()) {

            case ITestResult.SUCCESS:

                status = "Pass";

                break;

            case ITestResult.FAILURE:

                status = "Failed";

                break;

            case ITestResult.SKIP:

                status = "Skipped";

        }

        Reporter.log( "*****************************\t" +  result.getName() + " **Test Status:** " + status  +  "\t*****************************", true);

    }




    // This will return method names to the calling function

    private String returnMethodName(ITestNGMethod method) {

        return method.getRealClass().getSimpleName() + "." + method.getMethodName();

    }

}