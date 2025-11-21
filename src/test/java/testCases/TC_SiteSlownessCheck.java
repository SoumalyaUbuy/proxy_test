package testCases;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.HasDevTools;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import testBase.BaseClass;
import utilities.AlertManager;

/**
 * TC_SiteSlownessCheck – FINAL VERSION (NO PARALLEL CODE)
 *
 * ✔ No ThreadLocal
 * ✔ Uses your existing BaseClass driver exactly as-is
 * ✔ Tests 5 different URLs
 * ✔ Repeats test X times per URL
 * ✔ Measures actual Chrome DevTools Load time
 * ✔ Takes screenshots every iteration (not shown in Extent unless failure)
 * ✔ Sends Slack/email alerts if slow
 * ✔ Fails the test if any URL avg > threshold
 */
public class TC_SiteSlownessCheck extends BaseClass {

    private boolean waitForDocumentComplete(ChromeDriver driver, long timeoutMs) throws InterruptedException {
        long waited = 0;
        long poll = 200L;
        while (waited < timeoutMs) {
            try {
                Object ready = ((JavascriptExecutor) driver).executeScript("return document.readyState");
                if ("complete".equalsIgnoreCase(String.valueOf(ready))) {
                    return true;
                }
            } catch (Exception ignored) {}
            Thread.sleep(poll);
            waited += poll;
        }
        return false;
    }

    private long getLoadEventTimeMs(ChromeDriver driver) {
        try {
            Object result = ((JavascriptExecutor) driver).executeScript(
                    "try {" +
                            "var t = window.performance.timing;" +
                            "if (t.loadEventEnd && t.navigationStart) return t.loadEventEnd - t.navigationStart;" +

                            "var nav = window.performance.getEntriesByType('navigation');" +
                            "if (nav && nav.length > 0) return Math.round(nav[0].loadEventEnd - nav[0].startTime);" +

                            "return -1;" +
                            "} catch(e) { return -1; }"
            );

            if (result instanceof Number) return ((Number) result).longValue();
            return Long.parseLong(String.valueOf(result));
        } catch (Exception e) {
            return -1;
        }
    }

    @Test(groups = {"Sanity", "Regression"})
    public void test_site_slowness_multiple_urls() throws Exception {

        logger.info("*** Running Test: test_site_slowness_multiple_urls ***");

        Assert.assertTrue(driver instanceof ChromeDriver, "ChromeDriver required!");
        ChromeDriver chromeDriver = (ChromeDriver) driver;
//        Assert.assertTrue(driver instanceof HasDevTools,
//                "Driver must implement HasDevTools (needed for CDP).");
//        HasDevTools devtoolsDriver = (HasDevTools) driver;

        int iterations = Integer.parseInt(p.getProperty("site_slowness_iterations", "3"));
        double thresholdSeconds = Double.parseDouble(p.getProperty("site_slowness_threshold_s", "10"));
        long timeoutMs = 30000L;

        // 5 URLs you want to test
        List<String> urls = Arrays.asList(
                "https://www.ubuy.qa/en/",
                "https://www.ubuy.co.in",
                "https://www.a.ubuy.com.kw",
                "https://www.ubuy.qa/en/brand/hp",
                "https://www.ubuy.qa/ar/"
        );

        Reporter.log("Testing slowness on 5 URLs (no parallel mode)", true);
        Reporter.log("Iterations per URL: " + iterations, true);
        Reporter.log("Threshold (avg load time): " + thresholdSeconds + "s", true);

        // =====================================================================
        // Execute slowness check for EACH URL
        // =====================================================================
        for (String url : urls) {

            Reporter.log(
                    "====================================================\n" +
                            "Testing URL: " + url + "\n" +
                            "====================================================",
                    true
            );

            List<Long> times = new ArrayList<>();

            for (int i = 1; i <= iterations; i++) {

                Reporter.log("----- Iteration " + i + " -----", true);

                long wallStart = System.currentTimeMillis();

                chromeDriver.get(url);
                waitForDocumentComplete(chromeDriver, timeoutMs);

                long loadMs = getLoadEventTimeMs(chromeDriver);

                if (loadMs <= 0) {
                    loadMs = System.currentTimeMillis() - wallStart;
                    Reporter.log("LoadEvent API unavailable → fallback timing used", true);
                }

                times.add(loadMs);
                Reporter.log("Load Time (ms): " + loadMs, true);

                try {
                    String img = captureScreen("slowness_" + sanitize(url) + "_iter" + i);
                    Reporter.log("Screenshot saved: " + img, true);
                } catch (IOException ignored) {}
            }

            // =====================================================================
            // Compute min / max / avg for this URL
            // =====================================================================
            double min = Double.MAX_VALUE, max = Double.MIN_VALUE, sum = 0;

            for (long ms : times) {
                double sec = ms / 1000.0;
                min = Math.min(min, sec);
                max = Math.max(max, sec);
                sum += sec;
            }

            double avg = sum / times.size();
            String minStr = String.format("%.2f", min);
            String maxStr = String.format("%.2f", max);
            String avgStr = String.format("%.2f", avg);

            Reporter.log("RESULTS -->  Min: " + minStr + "s  |  Max: " + maxStr + "s  |  Avg: " + avgStr + "s", true);

            // =====================================================================
            // Fail & alert if avg > threshold
            // =====================================================================
            if (avg > thresholdSeconds) {
                String msg =
                        "[SITE SLOWNESS ALERT]\n" +
                                "URL: " + url + "\n" +
                                "Avg Load Time: " + avgStr + "s\n" +
                                "Threshold: " + thresholdSeconds + "s";

                if (Boolean.parseBoolean(p.getProperty("slack.alert.enabled", "false"))) {
                    AlertManager.sendSlackAlert(p.getProperty("slack.webhook.url"), msg);
                }

                if (Boolean.parseBoolean(p.getProperty("email.alert.enabled", "false"))) {
                    AlertManager.sendEmailAlert(
                            p.getProperty("email.host"),
                            Integer.parseInt(p.getProperty("email.port", "465")),
                            p.getProperty("email.username"),
                            p.getProperty("email.password"),
                            p.getProperty("email.from"),
                            p.getProperty("email.to"),
                            Boolean.parseBoolean(p.getProperty("email.ssl", "true")),
                            "Site Slowness Alert",
                            msg
                    );
                }

                try {
                    String failImg = captureScreen("slowness_FAIL_" + sanitize(url));
                    Reporter.log("Failure screenshot: " + failImg, true);
                } catch (IOException ignored) {}

                Assert.fail("Slowness detected → Avg load time " + avgStr + "s exceeds " + thresholdSeconds + "s for URL: " + url);
            }

            Reporter.log("URL completed successfully: " + url, true);
        }

        logger.info("*** COMPLETED Test: Site Slowness on 5 URLs ***");
    }

    private String sanitize(String url) {
        return url.replaceAll("[^A-Za-z0-9]", "_");
    }
}