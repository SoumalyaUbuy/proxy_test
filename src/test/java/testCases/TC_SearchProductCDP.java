package testCases;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.StringJoiner;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

import pageObjects.SearchPage;
import testBase.BaseClass;
import utilities.CDPNetworkInterceptor;
import utilities.CDPNetworkInterceptor.SearchProductResult;
import utilities.DebugFileWriter;
import utilities.AlertManager;

/**
 * TC_SearchProductCDP (FULL UPDATED)
 *
 * - Aggregates min/max search & detail response times across all iterations
 * - OOS detection (either XPath) with immediate screenshot when OOS
 * - Per-iteration failures are recorded and do not stop the loop
 * - Final aggregated Assert.fail(...) if any iteration-level issue or OOS% >= 50%
 */
public class TC_SearchProductCDP extends BaseClass {

    private String getRandomKeyword() {
        List<String> keywords = Arrays.asList(
                "wireless bluetooth headphones",
        "noise cancelling earbuds",
                "over ear gaming headset",
                "studio monitoring headphones",
                "true wireless stereo earbuds",
                "portable bluetooth speaker",
                "waterproof outdoor speaker",
                "smart home security camera",
                "4k action sports camera",
                "digital single lens camera",
                "mirrorless camera bundle",
                "portable mini projector",
                "1080p home theater projector",
                "4k ultra hd projector",
                "wifi enabled printer",
                "laser mono printer",
                "all in one inkjet printer",
                "portable photo printer",
                "usb c fast charger",
                "65w gan charger",
                "multiple device charger",
                "magnetic wireless charger",
                "universal travel adapter",
                "usb c docking station",
                "8k hdmi certified cable",
                "ultra high speed hdmi cable",
                "wireless charging power bank",
                "high capacity power bank",
                "solar powered power bank",
                "portable external ssd",
                "mechanical gaming keyboard",
                "wireless keyboard mouse combo",
                "rgb gaming mouse pad",
                "programmable gaming mouse",
                "ergonomic office keyboard",
                "gaming laptop cooling pad",
                "curved gaming monitor",
                "ultrawide computer monitor",
                "frameless ips monitor",
                "dual monitor arm mount",
                "adjustable standing desk",
                "electric height adjustable desk",
                "ergonomic office chair",
                "lumbar support office chair",
                "mesh breathable office chair",
                "compact home office desk",
                "noise reducing office partition",
                "smart digital alarm clock",
                "touch control table lamp",
                "adjustable desk reading lamp",
                "smart led light bulbs",
                "multicolor ambient light strip",
                "battery powered night light",
                "solar garden path lights",
                "outdoor waterproof string lights",
                "motion activated security lights",
                "wireless video doorbell",
                "smart home thermostat",
                "portable air cooler",
                "compact mini air conditioner",
                "smart wifi ceiling fan",
                "tower fan with remote",
                "cool mist ultrasonic humidifier",
                "essential oil aromatherapy diffuser",
                "large room air purifier",
                "hepa filter air purifier",
                "robot vacuum cleaner",
                "robotic vacuum mop combo",
                "cordless handheld vacuum",
                "lightweight upright vacuum",
                "steam mop floor cleaner",
                "home carpet deep cleaner",
                "kitchen knife block set",
                "stainless steel cookware set",
                "nonstick frying pan set",
                "cast iron Dutch oven",
                "ceramic bakeware set",
                "silicone baking mats",
                "electric pressure cooker",
                "stainless steel electric kettle",
                "temperature control kettle",
                "high power food processor",
                "compact personal blender",
                "professional stand mixer",
                "automatic espresso machine",
                "cold brew coffee maker",
                "stainless steel toaster oven",
                "air fryer oven combo",
                "digital food kitchen scale",
                "instant read meat thermometer",
                "bamboo cutting board set",
                "reusable silicone food bags",
                "oven safe mixing bowls",
                "glass meal prep containers",
                "insulated stainless steel bottle",
                "stainless steel lunch box",
                "leak proof bento lunch box",
                "thermal insulated lunch bag",
                "dish drying rack expandable",
                "over sink drying rack",
                "laundry folding drying stand",
                "collapsible storage bins",
                "vacuum sealed storage bags",
                "underbed storage organizer",
                "heavy duty clothes hangers",
                "large woven laundry basket",
                "fabric shoe storage organizer",
                "bamboo wardrobe storage box",
                "queen size bed mattress",
                "memory foam mattress topper",
                "orthopedic neck pillow",
                "cooling gel memory pillow",
                "microfiber bed sheet set",
                "luxury cotton comforter",
                "weighted blanket for sleep",
                "anti allergy pillow protector",
                "blackout thermal curtains",
                "room darkening roller blinds",
                "large area living room rug",
                "washable non slip rug",
                "modern wall art paintings",
                "floating wooden wall shelves",
                "indoor plant ceramic pots",
                "metal floor plant stand",
                "decorative fairy string lights",
                "foldable fabric futon sofa",
                "wooden coffee table set",
                "ergonomic gaming chair",
                "reclining gaming chair",
                "ultra soft bath towels",
                "quick dry bath mat",
                "shower caddy organizer",
                "rainfall shower head",
                "steam shower cleaner",
                "multi function hair dryer",
                "ceramic hair straightener",
                "automatic hair curler",
                "professional beard trimmer",
                "beard grooming kit",
                "nose and ear trimmer",
                "electric shaver for men",
                "premium safety razor set",
                "organic face moisturizer",
                "vitamin c facial serum",
                "retinol night cream",
                "exfoliating facial scrub",
                "hydrating sheet mask pack",
                "charcoal peel off mask",
                "deep cleansing face wash",
                "sulfate free shampoo",
                "keratin hair conditioner",
                "hair repair treatment mask",
                "organic argan hair oil",
                "professional makeup brushes",
                "full coverage foundation",
                "matte liquid lipstick set",
                "eyeshadow palette kit",
                "long lasting makeup setting spray",
                "women's running shoes",
                "women's chunky sneakers",
                "women's winter coat",
                "lightweight women's jacket",
                "high waist yoga leggings",
                "women's sports bra set",
                "women's mini backpack purse",
                "designer crossbody handbag",
                "genuine leather women's wallet",
                "men's casual sneakers",
                "men's running shoes",
                "men's cargo jogger pants",
                "men's cotton polo shirts",
                "men's waterproof winter jacket",
                "men's lightweight windbreaker",
                "men's leather belt set",
                "men's stainless steel watch",
                "travel laptop backpack",
                "anti theft laptop backpack",
                "hard shell carry on luggage",
                "4 wheel spinner suitcase",
                "large travel duffel bag",
                "portable digital luggage scale",
                "memory foam travel neck pillow",
                "compact travel umbrella",
                "waterproof hiking boots",
                "camping hiking backpack",
                "ultralight trekking poles",
                "sleeping bag for camping",
                "waterproof camping tent",
                "camping cookware mess kit",
                "rechargeable camping lantern",
                "usb rechargeable headlamp",
                "portable solar camping panel",
                "outdoor folding camping chair",
                "inflatable pool lounge chair",
                "heavy duty garden hose",
                "expandable garden hose",
                "electric high pressure washer",
                "garden pruning shears",
                "stainless steel hose nozzle",
                "automatic pet feeder",
                "smart pet water fountain",
                "retractable dog leash",
                "adjustable pet grooming brush",
                "orthopedic dog bed",
                "cat litter deodorizer",
                "pet hair lint remover",
                "cat climbing tower tree",
                "kids educational wooden toys",
                "kids bluetooth headphones",
                "magnetic building block set",
                "interactive learning tablet",
                "remote control stunt car",
                "kids waterproof school backpack",
                "baby diaper changing pad",
                "portable baby bottle warmer",
                "infant car seat stroller combo",
                "soft cotton baby swaddle blankets",
                "silicone baby feeding set",
                "baby safety cabinet locks",
                "smart digital thermometer",
                "blood pressure monitor",
                "pulse oximeter fingertip",
                "resistance workout bands",
                "adjustable dumbbell set",
                "foldable home treadmill",
                "exercise rowing machine",
                "indoor exercise bike magnetic",
                "yoga mat with alignment lines",
                "foam roller deep tissue",
                "ab roller wheel kit",
                "home gym adjustable bench",
                "mountain bike helmet",
                "cycling gloves padded",
                "carbon fiber phone case",
                "clear magsafe phone case",
                "tempered glass screen protector",
                "laptop cooling pad",
                "gaming console controller",
                "nintendo switch accessories",
                "playstation charging station",
                "xbox wireless controller",
                "4k streaming media player",
                "wifi mesh router system",
                "wireless barcode scanner",
                "thermal shipping label printer",
                "barcode label sticker rolls",
                "receipt thermal paper rolls",
                "disposable nitrile gloves",
                "touchless hand sanitizer dispenser",
                "safety industrial goggles",
                "noise reduction ear protectors",
                "toolbox drill set combo",
                "cordless electric drill",
                "heavy duty wrench set",
                "magnetic screwdriver sets",
                "precision tool kits",
                "folding utility knife",
                "stainless steel tape measure",
                "wall mounted bike rack",
                "car dashboard phone mount",
                "wireless car charger mount",
                "car scratch remover kit",
                "car vacuum portable",
                "waterproof car seat cover",
                "leather car steering cover",
                "tire pressure gauge digital",
                "car windshield sun shade",
                "motorcycle riding gloves",
                "motorcycle waterproof cover",
                "electric guitar starter kit",
                "guitar tuning pedal",
                "portable digital piano",
                "studio condenser microphone",
                "microphone boom arm stand",
                "sound absorbing foam panels",
                "professional ring light kit",
                "softbox photography lighting",
                "3d printer filament pla",
                "3d printer enclosure tent",
                "adjustable guitar stand",
                "premium acoustic guitar strings",
                "electric violin beginner set",
                "wood carving chisel set",
                "acrylic paint brush set",
                "adult coloring book set",
                "diamond painting art kit",
                "sewing machine portable",
                "knitting needle starter set",
                "reusable cotton shopping bags",
                "eco friendly bamboo toothbrushes",
                "biodegradable trash bags",
                "stainless steel reusable straws"


        );
        return keywords.get(new Random().nextInt(keywords.size()));
    }

    @Test(groups = {"Regression"})
    public void test_search_and_detail_performance_15_keywords() throws Exception {

        logger.info("*** Running Test: test_search_and_detail_performance_15_keywords ***");

        // Ensure ChromeDriver (or at least a driver that supports DevTools) is used
        Assert.assertTrue(driver instanceof ChromeDriver,
                "ChromeDriver required for DevTools (use local ChromeDriver or compatible RemoteWebDriver).");

        ChromeDriver chromeDriver = (ChromeDriver) driver;
        SearchPage searchPage = new SearchPage(driver);

        // Thresholds from config (with sensible defaults)
        long searchThreshold = Long.parseLong(p.getProperty("search_product_threshold_ms", "60000"));
        long detailThresholdMs = Long.parseLong(p.getProperty("detail_product_threshold_ms", "8000"));

        // Number of iterations (make configurable via config.properties if desired)
        int iterations = Integer.parseInt(p.getProperty("search_iterations", "3"));

        // Aggregation lists for response times
        List<Long> allSearchResponseTimes = new ArrayList<>();
        List<Long> allDetailResponseTimes = new ArrayList<>();

        // OOS counters
        int totalProductsChecked = 0;
        int totalProductsOOS = 0;

        // Collect per-iteration failures to report at the end (so iterations continue)
        List<String> failureMessages = new ArrayList<>();

        Reporter.log("Starting aggregated search/detail performance test", true);

        for (int i = 1; i <= iterations; i++) {

            String keyword = getRandomKeyword();
            String searchUrl = searchPage.buildSearchUrl(p.getProperty("appURL2"), keyword);

            Reporter.log("----- Iteration " + i + " / " + iterations + " -----", true);
            Reporter.log("Keyword: " + keyword, true);
            Reporter.log("Navigating to: " + searchUrl, true);

            long timeoutMs = 60000;

            try {
                // --------------------------
                // Capture search_product response via CDP interceptor
                // --------------------------
                SearchProductResult searchResult =
                        CDPNetworkInterceptor.captureFirstRequestResponse(
                                chromeDriver, timeoutMs,
                                () -> chromeDriver.get(searchUrl),
                                "search_product"
                        );

                int productCount = searchResult.getProductUrls().size();
                long searchRespTime = searchResult.getResponseTimeMs();
                long searchWaitTime = searchResult.getWaitForRequestMs();

                Reporter.log("search_product URL: " + searchResult.getRequestUrl(), true);
                Reporter.log("search_product Wait Time: " + searchWaitTime + "ms", true);
                Reporter.log("search_product Response Time: " + searchRespTime + "ms", true);
                Reporter.log("Product Count: " + productCount, true);

                // Save response time to aggregation
                allSearchResponseTimes.add(searchRespTime);

                // Save debug file
                String debugFile = DebugFileWriter.saveSearchResponse(
                        keyword,
                        searchResult.getRequestUrl(),
                        searchWaitTime,
                        searchRespTime,
                        productCount,
                        searchResult.getBody()
                );
                Reporter.log("Debug File: " + debugFile, true);

                // Screenshot after search (best-effort)
                try {
                    String imgPath = captureScreen("search_" + keyword.replaceAll("\\s+","_") + "_" + i);
                    Reporter.log("Search screenshot: " + imgPath, true);
                } catch (IOException e) {
                    Reporter.log("Failed to capture search screenshot: " + e.getMessage(), true);
                }

                // Non-fatal alert if search too slow
                if (searchRespTime > searchThreshold) {
                    String msg =
                            "[ALERT] search_product slow\n" +
                                    "Keyword: " + keyword + "\n" +
                                    "Response: " + searchRespTime + "ms\n" +
                                    "Threshold: " + searchThreshold + "ms\n" +
                                    "URL: " + searchResult.getRequestUrl();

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
                                "Search Product Slow",
                                msg
                        );
                    }

                    String fm = "Iteration " + i + " | Keyword '" + keyword + "' → search_product too slow: " + searchRespTime + "ms (threshold " + searchThreshold + "ms)";
                    Reporter.log(fm, true);
                    failureMessages.add(fm);
                }

                // Per-iteration non-fatal assertions (collect issues)
                try {
                    if (searchResult.getRequestUrl() == null) throw new AssertionError("search_product request not detected!");
                    if (searchResult.getBody() == null || searchResult.getBody().trim().isEmpty()) throw new AssertionError("search_product returned EMPTY body!");
                    if (productCount <= 0) throw new AssertionError("No product URLs found!");
                    if (searchRespTime > searchThreshold) throw new AssertionError("search_product is too slow!");
                } catch (AssertionError ae) {
                    try {
                        String imgPath = captureScreen("search_FAIL_" + keyword.replaceAll("\\s+","_") + "_" + i);
                        Reporter.log("Search failure screenshot: " + imgPath, true);
                    } catch (IOException ignored) {}
                    String fm = "Iteration " + i + " | Keyword '" + keyword + "' → " + ae.getMessage();
                    Reporter.log(fm, true);
                    failureMessages.add(fm);
                }

                // If no product URLs, continue to next iteration (but do not stop)
                if (productCount == 0) {
                    Reporter.log("No product URLs found for keyword: " + keyword + " — continuing to next keyword.", true);
                    continue;
                }

                // --------------------------
                // Pick a random product URL and test detail page
                // --------------------------
                List<String> urls = searchResult.getProductUrls();
                String productUrl = urls.get(new Random().nextInt(urls.size()));

                Reporter.log("Selected product URL: " + productUrl, true);

                SearchProductResult detailResult =
                        CDPNetworkInterceptor.captureFirstRequestResponse(
                                chromeDriver, timeoutMs,
                                () -> chromeDriver.get(productUrl),
                                "detail_product"
                        );

                long detailRespTime = detailResult.getResponseTimeMs();
                long detailWaitTime = detailResult.getWaitForRequestMs();

                Reporter.log("detail_product URL: " + detailResult.getRequestUrl(), true);
                Reporter.log("detail_product Wait Time: " + detailWaitTime + "ms", true);
                Reporter.log("detail_product Response Time: " + detailRespTime + "ms", true);

                // Add detail response time to aggregation
                allDetailResponseTimes.add(detailRespTime);

                // Screenshot after detail load (best-effort)
                try {
                    String imgPath = captureScreen("detail_" + keyword.replaceAll("\\s+","_") + "_" + i);
                    Reporter.log("Detail screenshot: " + imgPath, true);
                } catch (IOException e) {
                    Reporter.log("Failed to capture detail screenshot: " + e.getMessage(), true);
                }

                // Non-fatal detail threshold check
                if (detailRespTime > detailThresholdMs) {
                    String fm = "Iteration " + i + " | Keyword '" + keyword + "' → detail_product too slow: " + detailRespTime + "ms (threshold " + detailThresholdMs + "ms)";
                    Reporter.log(fm, true);
                    failureMessages.add(fm);
                    try {
                        String imgPath = captureScreen("detail_FAIL_" + keyword.replaceAll("\\s+","_") + "_" + i);
                        Reporter.log("Detail failure screenshot: " + imgPath, true);
                    } catch (IOException ignored) {}
                }

                // --------------------------
                // Robust OOS Detection (improved, avoids false positives)
                // --------------------------
                boolean isOOS = false;
                try {
                    // Brief wait for candidate availability elements (reduce timing-related false negatives)
                    WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                    try {
                        shortWait.until(ExpectedConditions.or(
                                ExpectedConditions.presenceOfElementLocated(By.xpath("//span[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'out of stock')]")),
                                ExpectedConditions.presenceOfElementLocated(By.xpath("//span[@id='availability-status']"))
                        ));
                    } catch (TimeoutException te) {
                        // no candidate elements appeared in 5s — proceed to findElements which will return empty lists
                        Reporter.log("No availability elements appeared within short wait (5s).", true);
                    }

                    // Candidate elements (we'll validate content strictly)
                    List<WebElement> elems1 = driver.findElements(By.xpath("//span[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'out of stock')]"));
                    List<WebElement> elems2 = driver.findElements(By.xpath("//span[@id='availability-status']"));

                    java.util.function.Predicate<WebElement> indicatesOOS = el -> {
                        try {
                            if (el == null || !el.isDisplayed()) return false;

                            // Normalize text (trim, single-space, lowercase)
                            String txt = el.getText();
                            String normalized = txt == null ? "" : txt.trim().toLowerCase().replaceAll("\\s+"," ");

                            // Log normalized text for debugging
                            Reporter.log("OOS-check element text: '" + normalized + "'", true);

                            // Primary textual checks (explicit phrases)
                            if (!normalized.isEmpty()) {
                                if (normalized.contains("out of stock") ||
                                        normalized.contains("sold out") ||
                                        normalized.contains("currently unavailable") ||
                                        normalized.contains("out of stock ✕") ||
                                        normalized.contains("unavailable")) {
                                    Reporter.log("Matched OOS via text for element: " + el.getAttribute("outerHTML"), true);
                                    return true;
                                }
                            }

                            // Secondary checks: aria-label or title attributes
                            String aria = el.getAttribute("aria-label");
                            if (aria != null && aria.toLowerCase().contains("out of stock")) {
                                Reporter.log("Matched OOS via aria-label: '" + aria + "'; element: " + el.getAttribute("outerHTML"), true);
                                return true;
                            }
                            String title = el.getAttribute("title");
                            if (title != null && title.toLowerCase().contains("out of stock")) {
                                Reporter.log("Matched OOS via title: '" + title + "'; element: " + el.getAttribute("outerHTML"), true);
                                return true;
                            }

                            // Tertiary check: class hints (only explicit tokens, avoid generic matches)
                            String cls = el.getAttribute("class");
                            if (cls != null) {
                                String lc = cls.toLowerCase();
                                if (lc.contains("out-of-stock") || lc.contains("sold-out") || lc.contains("oos") || lc.contains("is-out-of-stock")) {
                                    Reporter.log("Matched OOS via class attribute: '" + cls + "'; element: " + el.getAttribute("outerHTML"), true);
                                    return true;
                                }
                            }

                            // Not matched as OOS
                            return false;
                        } catch (Exception e) {
                            Reporter.log("Exception while evaluating OOS candidate element: " + e.getMessage(), true);
                            return false;
                        }
                    };

                    for (WebElement e : elems1) {
                        if (indicatesOOS.test(e)) {
                            isOOS = true;
                            break;
                        }
                    }
                    if (!isOOS) {
                        for (WebElement e : elems2) {
                            if (indicatesOOS.test(e)) {
                                isOOS = true;
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    Reporter.log("Exception while checking OOS XPaths: " + e.getMessage(), true);
                }

                totalProductsChecked++;
                if (isOOS) {
                    totalProductsOOS++;
                    Reporter.log("Product marked as OOS for URL: " + productUrl, true);

                    // Immediate screenshot on OOS (best-effort)
                    try {
                        String imgPath = captureScreen("OOS_" + keyword.replaceAll("\\s+","_") + "_" + i);
                        Reporter.log("OOS screenshot: " + imgPath, true);
                    } catch (IOException e) {
                        Reporter.log("Failed to capture OOS screenshot: " + e.getMessage(), true);
                    }

                } else {
                    Reporter.log("Product appears IN STOCK for URL: " + productUrl, true);
                }

                // Non-fatal check: detail request presence
                if (detailResult.getRequestUrl() == null) {
                    String fm = "Iteration " + i + " | Keyword '" + keyword + "' → detail_product request not detected!";
                    Reporter.log(fm, true);
                    failureMessages.add(fm);
                }

            } catch (Exception ex) {
                // Unexpected exception: record and continue
                String fm = "Iteration " + i + " | Keyword '" + keyword + "' → Exception: " + ex.getMessage();
                Reporter.log(fm, true);
                failureMessages.add(fm);
                try {
                    String imgPath = captureScreen("iteration_EXCEPTION_" + keyword.replaceAll("\\s+","_") + "_" + i);
                    Reporter.log("Exception screenshot: " + imgPath, true);
                } catch (IOException ignored) {}
            }

        } // end for iterations

        // -------------------------------
        // Post-run aggregation & reporting
        // -------------------------------
        if (!allSearchResponseTimes.isEmpty()) {
            long minSearch = Collections.min(allSearchResponseTimes);
            long maxSearch = Collections.max(allSearchResponseTimes);
            Reporter.log("SEARCH RESPONSE TIMES -> Min: " + minSearch + "ms | Max: " + maxSearch + "ms", true);
        } else {
            Reporter.log("No search response times recorded.", true);
        }

        if (!allDetailResponseTimes.isEmpty()) {
            long minDetail = Collections.min(allDetailResponseTimes);
            long maxDetail = Collections.max(allDetailResponseTimes);
            Reporter.log("DETAIL RESPONSE TIMES -> Min: " + minDetail + "ms | Max: " + maxDetail + "ms", true);
        } else {
            Reporter.log("No detail response times recorded.", true);
        }

        // OOS summary
        if (totalProductsChecked > 0) {
            double percentOOS = (100.0 * totalProductsOOS) / totalProductsChecked;
            String oosMsg = "OOS Summary: " + totalProductsOOS + " out of " + totalProductsChecked + " products are OOS (" + String.format("%.2f", percentOOS) + "%)";
            Reporter.log(oosMsg, true);

            if (percentOOS >= 50.0) {
                String fm = "OOS threshold breached: " + oosMsg;
                failureMessages.add(fm);
            }
        } else {
            Reporter.log("No product detail pages were checked for OOS.", true);
        }

        // Final aggregated failure if any
        if (!failureMessages.isEmpty()) {
            StringJoiner sj = new StringJoiner("\n");
            sj.add("One or more iterations reported issues:");
            for (String m : failureMessages) sj.add(" - " + m);
            Assert.fail(sj.toString());
        }

        logger.info("*** Test Completed Successfully (no aggregated failures) ***");
    }
}
