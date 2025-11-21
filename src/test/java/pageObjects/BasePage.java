package PageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;

/**
 * BasePage:
 * --------------------
 * - Parent class for all Page Objects.
 * - Initializes web elements using PageFactory.
 * - Stores WebDriver instance for child pages.
 */
public class BasePage {

    public WebDriver driver;   // Driver reference available for all pages

    public BasePage(WebDriver driver) {
        this.driver = driver;

        // Initializes @FindBy elements inside child page classes
        PageFactory.initElements(driver, this);
    }
}