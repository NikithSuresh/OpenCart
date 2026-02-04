package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {
    private final By searchInput = By.name("search");
    private final By searchButton = By.cssSelector("div#search button[type='button']");
    private final By currencyButton = By.cssSelector("form#form-currency button.dropdown-toggle");
    // Currency options are in the dropdown menu under name attribute
    private final By currencyOptions = By.cssSelector("form#form-currency ul.dropdown-menu li button");

    public void search(String keyword) {
        type(searchInput, keyword);
        click(searchButton);
        waitForPageLoad();
    }

    public void changeCurrencyToEuro() {
        click(currencyButton);
        wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(currencyOptions));
        // Look for "€ Euro" or button that contains "€"
        for (WebElement el : driver.findElements(currencyOptions)) {
            String txt = el.getText();
            if (txt != null && txt.toLowerCase().contains("€")) {
                el.click();
                waitForPageLoad();
                System.out.println("HomePage: Changed currency to Euro.");
                return;
            }
        }
        System.out.println("HomePage: Euro currency option not found, leaving default.");
    }
}