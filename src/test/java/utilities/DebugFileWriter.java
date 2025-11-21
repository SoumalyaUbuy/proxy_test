package utilities;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Writes a text file containing:
 * -------------------------------------
 * - keyword
 * - request URL
 * - timings
 * - product count
 * - raw response body
 *
 * Helps debugging when test fails.
 */
public class DebugFileWriter {

    public static String saveSearchResponse(
            String keyword,
            String requestUrl,
            long waitMs,
            long responseTimeMs,
            int productCount,
            String body) {

        try {
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String safeKeyword = keyword.replace(" ", "_");

            String fileName = "search_product_" + safeKeyword + "_" + ts + ".txt";
            String folder = System.getProperty("user.dir") + "/debug";

            File dir = new File(folder);
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, fileName);
            FileWriter fw = new FileWriter(file);

            fw.write("Keyword: " + keyword + "\n");
            fw.write("Request URL: " + requestUrl + "\n");
            fw.write("Wait Time (ms): " + waitMs + "\n");
            fw.write("Response Time (ms): " + responseTimeMs + "\n");
            fw.write("Product Count: " + productCount + "\n\n");

            fw.write("----- RAW RESPONSE BODY -----\n");
            fw.write(body == null ? "" : body);

            fw.close();
            return file.getAbsolutePath();
        }
        catch(Exception e) {
            return "Failed to write debug file: " + e.getMessage();
        }
    }
}