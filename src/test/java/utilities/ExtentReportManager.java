package utilities;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import testBase.BaseClass;

/**
 * ExtentReportManager:
 * ----------------------------------------------------
 * - Creates Extent HTML report
 * - Captures PASS/FAIL/SKIP events
 * - Attaches screenshots to failed tests
 * - Pulls Reporter.log() output into the report
 * - Auto-opens the report after finishing
 *
 * NOTE:
 * This class MUST be registered in testng.xml:
 *
 * <listeners>
 *     <listener class-name="utilities.ExtentReportManager"/>
 * </listeners>
 */
public class ExtentReportManager implements ITestListener {

    public ExtentSparkReporter sparkReporter;
    public ExtentReports extent;
    public ExtentTest test;

    String reportName;   // dynamic file name timestamped

    // ===========================================================
    // 1) onStart → When the test suite execution begins
    // ===========================================================
    @Override
    public void onStart(ITestContext testContext) {

        // Create timestamp for unique report name
        String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss")
                .format(new Date());

        reportName = "Test-Report-" + timeStamp + ".html";

        // Path: ./reports/Test-Report-xxxx.html
        sparkReporter = new ExtentSparkReporter(
                System.getProperty("user.dir") + "/reports/" + reportName);

        // ---- Report Configuration ----
        sparkReporter.config().setDocumentTitle("Ubuy Automation Report");
        sparkReporter.config().setReportName("Search Product API Testing");
        sparkReporter.config().setTheme(Theme.DARK);

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        // ---- System Info (displayed in report sidebar) ----
        extent.setSystemInfo("Application", "Ubuy");
        extent.setSystemInfo("Tester", System.getProperty("user.name"));

        String os = testContext.getCurrentXmlTest().getParameter("os");
        String browser = testContext.getCurrentXmlTest().getParameter("browser");

        extent.setSystemInfo("Operating System", os);
        extent.setSystemInfo("Browser", browser);

        List<String> groups = testContext.getCurrentXmlTest().getIncludedGroups();
        if (!groups.isEmpty()) {
            extent.setSystemInfo("Groups Run", groups.toString());
        }
    }

    // ===========================================================
    // 2) onTestSuccess → when a test case PASSES
    // ===========================================================
    @Override
    public void onTestSuccess(ITestResult result) {

        test = extent.createTest(result.getMethod().getMethodName());
        test.assignCategory(result.getMethod().getGroups());
        test.log(Status.PASS, "Test PASSED: " + result.getMethod().getMethodName());

        // include Reporter.log(...) into Extent report
        List<String> logs = org.testng.Reporter.getOutput(result);
        for (String s : logs) {
            test.info(s);
        }
    }

    // ===========================================================
    // 3) onTestFailure → when a test case FAILS
    // ===========================================================
    @Override
    public void onTestFailure(ITestResult result) {

        test = extent.createTest(result.getMethod().getMethodName());
        test.assignCategory(result.getMethod().getGroups());

        test.log(Status.FAIL, "Test FAILED: " + result.getMethod().getMethodName());
        test.log(Status.FAIL, "Reason: " + result.getThrowable());

        // include Reporter.log(...) into Extent report
        List<String> logs = org.testng.Reporter.getOutput(result);
        for (String s : logs) {
            test.info(s);
        }

        // ---- Capture screenshot ----
        try {
            String imgPath = new BaseClass().captureScreen(result.getMethod().getMethodName());
            test.addScreenCaptureFromPath(imgPath); // attach screenshot into HTML report
        }
        catch (IOException e) {
            test.warning("Could not attach screenshot: " + e.getMessage());
        }
    }

    // ===========================================================
    // 4) onTestSkipped → when test is SKIPPED
    // ===========================================================
    @Override
    public void onTestSkipped(ITestResult result) {

        test = extent.createTest(result.getMethod().getMethodName());
        test.assignCategory(result.getMethod().getGroups());

        test.log(Status.SKIP, "Test SKIPPED: " + result.getMethod().getMethodName());
        test.log(Status.INFO, "Reason: " + result.getThrowable());

        // include Reporter.log(...) into Extent report
        List<String> logs = org.testng.Reporter.getOutput(result);
        for (String s : logs) {
            test.info(s);
        }
    }

    // ===========================================================
    // 5) onFinish → After all tests complete
    // ===========================================================
    @Override
    public void onFinish(ITestContext testContext) {

        extent.flush();   // Write report to HTML file

        // Auto-open the report
        String reportPath = System.getProperty("user.dir") + "/reports/" + reportName;
        File reportFile = new File(reportPath);

        try {
            Desktop.getDesktop().browse(reportFile.toURI());
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}