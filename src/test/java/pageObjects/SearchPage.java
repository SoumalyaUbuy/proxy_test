package pageObjects;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import PageObjects.BasePage;
import org.openqa.selenium.WebDriver;

/**
 * SearchPage:
 * -----------------------
 * - Builds the search URL by encoding the keyword
 * - Page objects for search UI (if needed in future)
 */
public class SearchPage extends BasePage {

    public SearchPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Builds URL:
     * baseSearchUrl = https://www.ubuy.qa/en/search/?ref_p=ser_tp&q=
     * keyword = "men jackets"
     *
     * Output:
     * https://www.ubuy.qa/en/search/?ref_p=ser_tp&q=men+jackets
     */
    public String buildSearchUrl(String baseSearchUrl, String keyword) {
        try {
            String encoded = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
            return baseSearchUrl + encoded;
        } catch (Exception e) {
            throw new RuntimeException("Error encoding keyword: " + keyword, e);
        }
    }
}