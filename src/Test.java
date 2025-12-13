package src;

public class Test {
    private String testName;
    private TestResult testResult;
    private String exception;

    public void setException(String exception) {
        this.exception = exception;
    }

    public Test setTestName(String testName) {
        this.testName = testName;
        return this;
    }

    public void setTestResult(TestResult testResult) {
        this.testResult = testResult;
    }

    public String getException( ) {
        return this.exception ;
    }

    public String getTestName( ) {
        return this.testName;
    }

    public TestResult getTestResult( ) {
       return this.testResult;
    }

}
