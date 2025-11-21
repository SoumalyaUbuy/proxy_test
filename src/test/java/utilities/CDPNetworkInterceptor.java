package utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.HasDevTools;

// IMPORTANT:
// Use the SAME version as your pom.xml selenium-devtools artifact
// Example: v142 for Selenium 4.38 + Chrome 142
import org.openqa.selenium.devtools.v142.network.Network;
import org.openqa.selenium.devtools.v142.network.model.RequestId;
import org.openqa.selenium.devtools.v142.network.model.LoadingFailed;
import org.openqa.selenium.devtools.v142.network.model.LoadingFinished;
import org.openqa.selenium.devtools.v142.network.model.ResponseReceived;

/**
 * CDPNetworkInterceptor (Stable Version - ALWAYS uses JS Fetch for body)
 * ---------------------------------------------------------------------
 * - captures FIRST request to a matching substring (e.g., "search_product")
 * - measures request start + finish time (headers or finished download)
 * - Response BODY is fetched using JavaScript fetch(), not CDP
 * - better handling for redirects / id mismatches by mapping requestId->url
 */
public class CDPNetworkInterceptor {

    // -------------------------------------------------------------------------
    // Result Object Returned Back to Test Class
    // -------------------------------------------------------------------------
    public static class SearchProductResult {
        private final String body;
        private final long waitForRequestMs;
        private final long responseTimeMs;
        private final String requestUrl;
        private final List<String> productUrls;

        public SearchProductResult(
                String body,
                long waitForRequestMs,
                long responseTimeMs,
                String requestUrl,
                List<String> productUrls
        ) {
            this.body = body;
            this.waitForRequestMs = waitForRequestMs;
            this.responseTimeMs = responseTimeMs;
            this.requestUrl = requestUrl;
            this.productUrls = productUrls;
        }

        public String getBody() { return body; }
        public long getWaitForRequestMs() { return waitForRequestMs; }
        public long getResponseTimeMs() { return responseTimeMs; }
        public String getRequestUrl() { return requestUrl; }
        public List<String> getProductUrls() { return productUrls; }
    }

    // -------------------------------------------------------------------------
    // Existing convenience method kept for backward-compatibility
    // -------------------------------------------------------------------------
    public static SearchProductResult captureFirstSearchProductResponse(
            ChromeDriver driver,
            long timeoutMs,
            Runnable trigger
    ) throws InterruptedException {
        return captureFirstRequestResponse(driver, timeoutMs, trigger, "search_product");
    }

    // -------------------------------------------------------------------------
    // New: Generic method to capture first request whose URL contains matchSubstring
    // e.g., matchSubstring = "search_product" or "detail_product"
    // -------------------------------------------------------------------------
    public static SearchProductResult captureFirstRequestResponse(
            ChromeDriver driver,
            long timeoutMs,
            Runnable trigger,
            String matchSubstring
    ) throws InterruptedException {

        DevTools devTools = ((HasDevTools) driver).getDevTools();
        devTools.createSession();

        // Enable network
        devTools.send(Network.enable(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));

        // Thread-safe containers
        AtomicReference<RequestId> requestIdRef = new AtomicReference<>();
        AtomicReference<String> capturedUrl = new AtomicReference<>();

        // Map requestId -> start timestamp (ms)
        ConcurrentHashMap<RequestId, Long> startTimes = new ConcurrentHashMap<>();
        // Map requestId -> url (helps when requestId changes due to redirect)
        ConcurrentHashMap<RequestId, String> idToUrl = new ConcurrentHashMap<>();

        AtomicReference<Long> finishTime = new AtomicReference<>();

        // =====================================================================
        // Listener 1: requestWillBeSent → capture FIRST matching request
        // =====================================================================
        devTools.addListener(Network.requestWillBeSent(), event -> {
            String url = event.getRequest().getUrl();
            RequestId rid = event.getRequestId();

            // Store id -> url
            idToUrl.put(rid, url);

            // If we haven't captured a matching request yet and this URL contains matchSubstring, capture it
            if (url.contains(matchSubstring) && requestIdRef.get() == null) {
                requestIdRef.set(rid);
                capturedUrl.set(url);

                // mark start time for this id
                startTimes.put(rid, System.currentTimeMillis());

                System.out.println("[CDP] " + matchSubstring + " REQUEST detected. id=" + rid + " url=" + url);
            } else {
                // log other requests for debugging
                System.out.println("[CDP] requestWillBeSent: id=" + rid + " url=" + url);
            }

            // If this request has a redirectResponse, log it for debugging.
            if (event.getRedirectResponse() != null) {
                System.out.println("[CDP] requestWillBeSent contains redirectResponse for id=" + rid);
                startTimes.putIfAbsent(rid, System.currentTimeMillis());
            }
        });

        // =====================================================================
        // Listener 2: responseReceived → headers arrived (useful measurement)
        // =====================================================================
        devTools.addListener(Network.responseReceived(), (ResponseReceived rr) -> {
            RequestId rid = rr.getRequestId();
            String url = rr.getResponse() != null ? rr.getResponse().getUrl() : idToUrl.get(rid);
            int status = rr.getResponse() != null ? rr.getResponse().getStatus().intValue() : -1;

            System.out.println("[CDP] responseReceived: id=" + rid + " url=" + url + " status=" + status);

            if (requestIdRef.get() != null) {
                boolean matchById = rid.equals(requestIdRef.get());
                boolean matchByUrl = (capturedUrl.get() != null && capturedUrl.get().equals(url));
                if (matchById || matchByUrl) {
                    boolean set = finishTime.compareAndSet(null, System.currentTimeMillis());
                    if (set) {
                        System.out.println("[CDP] responseReceived matched " + matchSubstring + " -> finishTime set. id=" + rid);
                    }
                }
            }
        });

        // =====================================================================
        // Listener 3: loadingFinished → marks END of download
        // =====================================================================
        devTools.addListener(Network.loadingFinished(), (LoadingFinished lf) -> {
            RequestId rid = lf.getRequestId();
            String url = idToUrl.get(rid);
            System.out.println("[CDP] loadingFinished: id=" + rid + " url=" + url + " encodedDataLength=" + lf.getEncodedDataLength());

            if (requestIdRef.get() != null) {
                boolean matchById = rid.equals(requestIdRef.get());
                boolean matchByUrl = (capturedUrl.get() != null && capturedUrl.get().equals(url));
                if (matchById || matchByUrl) {
                    boolean set = finishTime.compareAndSet(null, System.currentTimeMillis());
                    if (set) {
                        System.out.println("[CDP] " + matchSubstring + " loadingFinished captured. id=" + rid);
                    }
                }
            }
        });

        // =====================================================================
        // Listener 4: loadingFailed → catch failures too
        // =====================================================================
        devTools.addListener(Network.loadingFailed(), (LoadingFailed lf) -> {
            RequestId rid = lf.getRequestId();
            String url = idToUrl.get(rid);
            System.out.println("[CDP] loadingFailed: id=" + rid + " url=" + url + " errorText=" + lf.getErrorText());

            if (requestIdRef.get() != null) {
                boolean matchById = rid.equals(requestIdRef.get());
                boolean matchByUrl = (capturedUrl.get() != null && capturedUrl.get().equals(url));
                if (matchById || matchByUrl) {
                    boolean set = finishTime.compareAndSet(null, System.currentTimeMillis());
                    if (set) {
                        System.out.println("[CDP] " + matchSubstring + " loadingFailed captured. id=" + rid);
                    }
                }
            }
        });

        // ---------------------------------------------------------------------
        // Run the trigger (driver.get(searchUrl) or driver.navigate...)
        // ---------------------------------------------------------------------
        trigger.run();

        // ---------------------------------------------------------------------
        // Wait until FIRST matching request is detected
        // ---------------------------------------------------------------------
        long waited = 0L;
        long poll = 200L;

        while (requestIdRef.get() == null && waited < timeoutMs) {
            Thread.sleep(poll);
            waited += poll;
        }

        if (requestIdRef.get() == null) {
            // cleanup listeners/session before returning
            try {
                devTools.clearListeners();
            } catch (Exception ignored) {}
            try { devTools.close(); } catch (Exception ignored) {}
            try { devTools.clearListeners(); } catch (Exception ignored) {}

            // Didn't detect matching request within timeout
            return new SearchProductResult("", waited, 0, null, new ArrayList<>());
        }

        // ---------------------------------------------------------------------
        // Wait for loadingFinished/responseReceived/loadingFailed event
        // (max 5 seconds extra)
        // ---------------------------------------------------------------------
        long extra = 0;
        while (finishTime.get() == null && extra < 5000) {
            Thread.sleep(100);
            extra += 100;
        }

        // ---------------------------------------------------------------------
        // Compute response time (use start timestamp from the mapped id if present)
        // ---------------------------------------------------------------------
        long responseTimeMs = 0;

        Long start = startTimes.get(requestIdRef.get());
        Long finish = finishTime.get();

        // If start is null (maybe because of redirect and new id), attempt to find a start time by URL
        if (start == null && capturedUrl.get() != null) {
            for (RequestId rid : startTimes.keySet()) {
                String url = idToUrl.get(rid);
                if (capturedUrl.get().equals(url)) {
                    start = startTimes.get(rid);
                    break;
                }
            }
        }

        if (start != null && finish != null) {
            responseTimeMs = finish - start;
        }

        // ---------------------------------------------------------------------
        // ALWAYS fetch response body using JS fetch() — more reliable than CDP body
        // Use capturedUrl; if null fallback to first id->url entry.
        // ---------------------------------------------------------------------
        String toFetch = capturedUrl.get();
        if (toFetch == null && !idToUrl.isEmpty()) {
            // fallback: pick any url from map (unlikely)
            toFetch = idToUrl.values().iterator().next();
        }

        String responseBody = null;
        try {
            if (toFetch != null) {
                responseBody = (String) ((JavascriptExecutor) driver)
                        .executeScript(
                                "return fetch(arguments[0]).then(r => r.text()).catch(e => 'ERROR fetch JS: ' + e.toString());",
                                toFetch
                        );
            } else {
                responseBody = "ERROR: No URL to fetch body from";
            }
        } catch (Exception e) {
            responseBody = "ERROR fetching body via JS: " + e.getMessage();
        }

        // ---------------------------------------------------------------------
        // Extract product URLs (only meaningful if the body contains product links)
        // ---------------------------------------------------------------------
        List<String> urls = extractProductUrls(responseBody);

        // cleanup listeners/session before returning
        try {
            devTools.clearListeners();
        } catch (Exception ignored) {}
        try { devTools.close(); } catch (Exception ignored) {}
        try { devTools.clearListeners(); } catch (Exception ignored) {}

        return new SearchProductResult(
                responseBody,
                waited,
                responseTimeMs,
                capturedUrl.get(),
                urls
        );
    }

    // -------------------------------------------------------------------------
    // Helper: Extract product URLs via regex
    // -------------------------------------------------------------------------
    private static List<String> extractProductUrls(String body) {
        List<String> urls = new ArrayList<>();
        if (body == null) return urls;

        Pattern p = Pattern.compile("https://www\\.ubuy\\.qa/en/product[^\"]*");
        Matcher m = p.matcher(body);

        while (m.find()) urls.add(m.group());

        return urls;
    }
}
