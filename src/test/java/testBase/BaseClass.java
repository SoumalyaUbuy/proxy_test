//package testBase;
//
//import java.io.File;
//import java.io.FileReader;
//import java.io.IOException;
//import java.net.URL;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.text.SimpleDateFormat;
//import java.time.Duration;
//import java.util.Date;
//import java.util.List;
//import java.util.Properties;
//
//import org.apache.commons.lang3.RandomStringUtils;
//import org.openqa.selenium.OutputType;
//import org.openqa.selenium.Platform;
//import org.openqa.selenium.TakesScreenshot;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.chrome.ChromeDriver;
//import org.openqa.selenium.edge.EdgeDriver;
//import org.openqa.selenium.firefox.FirefoxDriver;
//import org.openqa.selenium.remote.DesiredCapabilities;
//import org.openqa.selenium.remote.RemoteWebDriver;
//import org.testng.Reporter;
//import org.testng.annotations.AfterClass;
//import org.testng.annotations.BeforeClass;
//import org.testng.annotations.Parameters;
//
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//
///**
// * BaseClass:
// * -----------------------------
// * - Loads .env (if present)
// * - Loads config file
// * - Overrides sensitive config values with .env values
// * - Starts WebDriver (local / remote)
// * - Handles browser setup / teardown
// * - Provides screenshot method for Extent report
// */
//public class BaseClass {
//
//    public static WebDriver driver;  // Shared driver instance
//    public Logger logger;            // Logging
//    public Properties p;             // Config properties
//
//    /**
//     * Load .env file from project root into System properties.
//     * Lines starting with # or empty lines are ignored.
//     * Keys/values may be quoted.
//     */
//    public void loadEnvFile() {
//        try {
//            Path envPath = Paths.get(".env");
//            if (!envPath.toFile().exists()) return;
//
//            List<String> lines = java.nio.file.Files.readAllLines(envPath);
//            for (String line : lines) {
//                if (line == null) continue;
//                line = line.trim();
//                if (line.isEmpty() || line.startsWith("#")) continue;
//                // split on first '=' only
//                String[] parts = line.split("=", 2);
//                if (parts.length != 2) continue;
//                String key = parts[0].trim();
//                String val = parts[1].trim();
//                // remove surrounding quotes if present
//                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
//                    val = val.substring(1, val.length() - 1);
//                }
//                // store into System properties (so code can read via System.getProperty)
//                if (!key.isEmpty()) {
//                    System.setProperty(key, val);
//                }
//            }
//            System.out.println("Loaded .env into System properties (if .env present).");
//        } catch (Exception e) {
//            System.out.println("Failed to load .env file: " + e.getMessage());
//        }
//    }
//
//    /**
//     * Helper: read from System properties first (two styles), then fallback to config properties.
//     * sysKeyUpperUnderscore example: SLACK_WEBHOOK_URL (optional)
//     */
//    public String getFromEnvOrConfig(String propKey, String sysKeyUpperUnderscore, String defaultVal) {
//        // 1) Try System properties (as loaded by loadEnvFile)
//        String v = System.getProperty(propKey);
//        if (v != null && !v.trim().isEmpty()) return v.trim();
//
//        // 2) Try environment variables (in case someone exported them)
//        try {
//            String envName = (sysKeyUpperUnderscore != null) ? sysKeyUpperUnderscore : propKey.toUpperCase().replace('.', '_');
//            String envVal = System.getenv(envName);
//            if (envVal != null && !envVal.trim().isEmpty()) return envVal.trim();
//        } catch (Exception ignored) {}
//
//        // 3) Try config.properties
//        if (p != null) {
//            String propVal = p.getProperty(propKey);
//            if (propVal != null && !propVal.trim().isEmpty()) return propVal.trim();
//        }
//
//        // 4) default
//        return defaultVal;
//    }
//
//    @BeforeClass
//    @Parameters({"os","browser"})
//    public void setup(String os, String br) throws IOException
//    {
//        // -------- LOAD .env (if present) --------
//        loadEnvFile();
//
//        // -------- READ CONFIG FILE --------
//        FileReader file = new FileReader("./src/test/resources/config.properties");
//        p = new Properties();
//        p.load(file);
//
//        logger = LogManager.getLogger(this.getClass());
//        logger.info("===== Starting Test Setup =====");
//
//        // -------- OVERRIDE sensitive props from .env or env variables (if present) --------
//        // Slack
//        String slackWebhook = getFromEnvOrConfig("slack.webhook.url", "SLACK_WEBHOOK_URL", p.getProperty("slack.webhook.url", ""));
//        if (slackWebhook != null && !slackWebhook.isEmpty()) p.setProperty("slack.webhook.url", slackWebhook);
//
//        // Email
//        String emailHost = getFromEnvOrConfig("email.host", "EMAIL_HOST", p.getProperty("email.host", ""));
//        if (emailHost != null && !emailHost.isEmpty()) p.setProperty("email.host", emailHost);
//
//        String emailPort = getFromEnvOrConfig("email.port", "EMAIL_PORT", p.getProperty("email.port", ""));
//        if (emailPort != null && !emailPort.isEmpty()) p.setProperty("email.port", emailPort);
//
//        String emailUser = getFromEnvOrConfig("email.username", "EMAIL_USERNAME", p.getProperty("email.username", ""));
//        if (emailUser != null && !emailUser.isEmpty()) p.setProperty("email.username", emailUser);
//
//        String emailPass = getFromEnvOrConfig("email.password", "EMAIL_PASSWORD", p.getProperty("email.password", ""));
//        if (emailPass != null && !emailPass.isEmpty()) p.setProperty("email.password", emailPass);
//
//        String emailFrom = getFromEnvOrConfig("email.from", "EMAIL_FROM", p.getProperty("email.from", ""));
//        if (emailFrom != null && !emailFrom.isEmpty()) p.setProperty("email.from", emailFrom);
//
//        String emailTo = getFromEnvOrConfig("email.to", "EMAIL_TO", p.getProperty("email.to", ""));
//        if (emailTo != null && !emailTo.isEmpty()) p.setProperty("email.to", emailTo);
//
//        // Log to verify (safe to log keys but not passwords in real prod — this is for testing)
//        Reporter.log("Using slack.webhook.url=" + (p.getProperty("slack.webhook.url") != null ? "[REDACTED]" : "not-set"), true);
//        Reporter.log("Using email.host=" + p.getProperty("email.host"), true);
//        Reporter.log("Using email.username=" + (p.getProperty("email.username") != null ? p.getProperty("email.username").replaceAll("(.).*(.@.*)", "$1***$2") : "not-set"), true);
//
//        // -------- REMOTE EXECUTION --------
//        if(p.getProperty("execution_env").equalsIgnoreCase("remote"))
//        {
//            DesiredCapabilities cap = new DesiredCapabilities();
//
//            // OS selection
//            if(os.equalsIgnoreCase("windows")) cap.setPlatform(Platform.WIN11);
//            else if(os.equalsIgnoreCase("linux")) cap.setPlatform(Platform.LINUX);
//            else if(os.equalsIgnoreCase("mac")) cap.setPlatform(Platform.MAC);
//
//            // Browser selection
//            switch(br.toLowerCase()) {
//                case "chrome": cap.setBrowserName("chrome"); break;
//                case "edge": cap.setBrowserName("MicrosoftEdge"); break;
//                case "firefox": cap.setBrowserName("firefox"); break;
//            }
//
//            driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"), cap);
//        }
//
//        // -------- LOCAL EXECUTION --------
//        if(p.getProperty("execution_env").equalsIgnoreCase("local"))
//        {
//            switch(br.toLowerCase())
//            {
//                case "chrome": driver = new ChromeDriver(); break;
//                case "edge": driver = new EdgeDriver(); break;
//                case "firefox": driver = new FirefoxDriver(); break;
//            }
//        }
//
//        driver.manage().deleteAllCookies();
//        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
//
//        // Open the base search URL (just initial load)
//        driver.get(p.getProperty("appURL2"));
//        driver.manage().window().maximize();
//    }
//
//    @AfterClass
//    public void tearDown() {
//        logger.info("===== Closing Browser =====");
//        driver.quit();
//    }
//
//    // ---------- UTILITY: RANDOMS ----------
//    public String randomeString() { return RandomStringUtils.randomAlphabetic(5); }
//    public String randomeNumber() { return RandomStringUtils.randomNumeric(10); }
//    public String randomeAlphaNumberic() {
//        return RandomStringUtils.randomAlphabetic(3) + "@" + RandomStringUtils.randomNumeric(3);
//    }
//
//    // --------- SCREENSHOT (used by ExtentReportManager) ----------
//    public String captureScreen(String tname) throws IOException {
//
//        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
//
//        TakesScreenshot ts = (TakesScreenshot) driver;
//        File sourceFile = ts.getScreenshotAs(OutputType.FILE);
//
//        String targetPath = System.getProperty("user.dir")+
//                "/screenshots/" + tname + "_" + timeStamp + ".png";
//
//        File targetFile = new File(targetPath);
//        sourceFile.renameTo(targetFile);
//
//        return targetPath;
//    }
//}




package testBase;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import org.apache.commons.lang3.RandomStringUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.Platform;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Reporter;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * BaseClass:
 * -----------------------------
 * - Loads .env (if present)
 * - Loads config file
 * - Overrides sensitive config values with .env values
 * - Starts WebDriver (local / remote)
 * - Handles browser setup / teardown
 * - Provides screenshot method for Extent report
 */
public class BaseClass {

    public WebDriver driver;  // now instance-level (not static) to avoid cross-thread leakage
    public Logger logger;            // Logging
    public Properties p;             // Config properties

    /**
     * Load .env file from project root into System properties.
     * Lines starting with # or empty lines are ignored.
     * Keys/values may be quoted.
     */
    public void loadEnvFile() {
        try {
            Path envPath = Paths.get(".env");
            if (!envPath.toFile().exists()) return;

            List<String> lines = java.nio.file.Files.readAllLines(envPath);
            for (String line : lines) {
                if (line == null) continue;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                // split on first '=' only
                String[] parts = line.split("=", 2);
                if (parts.length != 2) continue;
                String key = parts[0].trim();
                String val = parts[1].trim();
                // remove surrounding quotes if present
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    val = val.substring(1, val.length() - 1);
                }
                // store into System properties (so code can read via System.getProperty)
                if (!key.isEmpty()) {
                    System.setProperty(key, val);
                }
            }
            System.out.println("Loaded .env into System properties (if .env present).");
        } catch (Exception e) {
            System.out.println("Failed to load .env file: " + e.getMessage());
        }
    }

    /**
     * Helper: read from System properties first (two styles), then fallback to config properties.
     * sysKeyUpperUnderscore example: SLACK_WEBHOOK_URL (optional)
     */
    public String getFromEnvOrConfig(String propKey, String sysKeyUpperUnderscore, String defaultVal) {
        // 1) Try System properties (as loaded by loadEnvFile)
        String v = System.getProperty(propKey);
        if (v != null && !v.trim().isEmpty()) return v.trim();

        // 2) Try environment variables (in case someone exported them)
        try {
            String envName = (sysKeyUpperUnderscore != null) ? sysKeyUpperUnderscore : propKey.toUpperCase().replace('.', '_');
            String envVal = System.getenv(envName);
            if (envVal != null && !envVal.trim().isEmpty()) return envVal.trim();
        } catch (Exception ignored) {}

        // 3) Try config.properties
        if (p != null) {
            String propVal = p.getProperty(propKey);
            if (propVal != null && !propVal.trim().isEmpty()) return propVal.trim();
        }

        // 4) default
        return defaultVal;
    }

    @BeforeClass
    @Parameters({"os","browser"})
    public void setup(String os, String br) throws IOException
    {
        // -------- LOAD .env (if present) --------
        loadEnvFile();

        // -------- READ CONFIG FILE (try-with-resources) --------
        try (FileReader file = new FileReader("./src/test/resources/config.properties")) {
            p = new Properties();
            p.load(file);
        }

        logger = LogManager.getLogger(this.getClass());
        logger.info("===== Starting Test Setup =====");

        // -------- OVERRIDE sensitive props from .env or env variables (if present) --------
        // Slack
        String slackWebhook = getFromEnvOrConfig("slack.webhook.url", "SLACK_WEBHOOK_URL", p.getProperty("slack.webhook.url", ""));
        if (slackWebhook != null && !slackWebhook.isEmpty()) p.setProperty("slack.webhook.url", slackWebhook);

        // Email
        String emailHost = getFromEnvOrConfig("email.host", "EMAIL_HOST", p.getProperty("email.host", ""));
        if (emailHost != null && !emailHost.isEmpty()) p.setProperty("email.host", emailHost);

        String emailPort = getFromEnvOrConfig("email.port", "EMAIL_PORT", p.getProperty("email.port", ""));
        if (emailPort != null && !emailPort.isEmpty()) p.setProperty("email.port", emailPort);

        String emailUser = getFromEnvOrConfig("email.username", "EMAIL_USERNAME", p.getProperty("email.username", ""));
        if (emailUser != null && !emailUser.isEmpty()) p.setProperty("email.username", emailUser);

        String emailPass = getFromEnvOrConfig("email.password", "EMAIL_PASSWORD", p.getProperty("email.password", ""));
        if (emailPass != null && !emailPass.isEmpty()) p.setProperty("email.password", emailPass);

        String emailFrom = getFromEnvOrConfig("email.from", "EMAIL_FROM", p.getProperty("email.from", ""));
        if (emailFrom != null && !emailFrom.isEmpty()) p.setProperty("email.from", emailFrom);

        String emailTo = getFromEnvOrConfig("email.to", "EMAIL_TO", p.getProperty("email.to", ""));
        if (emailTo != null && !emailTo.isEmpty()) p.setProperty("email.to", emailTo);

        // Log to verify (safe to log keys but not passwords in real prod — this is for testing)
        Reporter.log("Using slack.webhook.url=" + (p.getProperty("slack.webhook.url") != null ? "[REDACTED]" : "not-set"), true);
        Reporter.log("Using email.host=" + p.getProperty("email.host"), true);
        Reporter.log("Using email.username=" + (p.getProperty("email.username") != null ? p.getProperty("email.username").replaceAll("(.).*(.@.*)", "$1***$2") : "not-set"), true);

        // -------- REMOTE EXECUTION --------
        if(p.getProperty("execution_env").equalsIgnoreCase("remote"))
        {
            DesiredCapabilities cap = new DesiredCapabilities();

            // OS selection
            if(os.equalsIgnoreCase("windows")) cap.setPlatform(Platform.WIN11);
            else if(os.equalsIgnoreCase("linux")) cap.setPlatform(Platform.LINUX);
            else if(os.equalsIgnoreCase("mac")) cap.setPlatform(Platform.MAC);

            // Browser selection
            switch(br.toLowerCase()) {
                case "chrome": cap.setBrowserName("chrome"); break;
                case "edge": cap.setBrowserName("MicrosoftEdge"); break;
                case "firefox": cap.setBrowserName("firefox"); break;
            }

            this.driver = new RemoteWebDriver(new URL("http://localhost:4444/wd/hub"), cap);
        }

        // -------- LOCAL EXECUTION --------
        if(p.getProperty("execution_env").equalsIgnoreCase("local"))
        {
            switch(br.toLowerCase())
            {
                case "chrome": this.driver = new ChromeDriver(); break;
                case "edge": this.driver = new EdgeDriver(); break;
                case "firefox": this.driver = new FirefoxDriver(); break;
            }
        }

        // prefer explicit waits; keep implicit wait short to avoid interfering with explicit waits
        this.driver.manage().deleteAllCookies();
        this.driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        this.driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));

        // Open the base search URL (just initial load)
        this.driver.get(p.getProperty("appURL2"));
        this.driver.manage().window().maximize();
    }

    @AfterClass
    public void tearDown() {
        logger.info("===== Closing Browser =====");
        try {
            if (this.driver != null) {
                this.driver.quit();
            }
        } catch (Exception e) {
            logger.warn("Error during driver.quit(): " + e.getMessage());
        }
    }

    // ---------- UTILITY: RANDOMS ----------
    public String randomString() { return RandomStringUtils.randomAlphabetic(5); }
    public String randomNumber() { return RandomStringUtils.randomNumeric(10); }
    public String randomAlphaNumeric() {
        return RandomStringUtils.randomAlphabetic(3) + "@" + RandomStringUtils.randomNumeric(3);
    }

    // --------- SCREENSHOT (used by ExtentReportManager) ----------
    public String captureScreen(String tname) throws IOException {

        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        TakesScreenshot ts = (TakesScreenshot) this.driver;
        File sourceFile = ts.getScreenshotAs(OutputType.FILE);

        Path targetPath = Paths.get(System.getProperty("user.dir"), "screenshots", tname + "_" + timeStamp + ".png");
        Files.createDirectories(targetPath.getParent());
        // move file atomically where possible
        Files.move(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        return targetPath.toString();
    }
}

