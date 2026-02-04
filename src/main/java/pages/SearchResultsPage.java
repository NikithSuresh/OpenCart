package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SearchResultsPage extends BasePage {
    private final By productTitles = By.cssSelector(".product-layout .caption h4 a");
    private final By addToCartButtons = By.cssSelector(".product-layout .button-group button[onclick*='cart.add']");

    public void addFirstResultToCart() {
        waitForPageLoad();
        // Click "Add to Cart" for the first product visible
        List<WebElement> addBtns = driver.findElements(addToCartButtons);
        if (!addBtns.isEmpty()) {
            addBtns.get(0).click();
            // wait for alert success (green)
            try {
                wait.until(d -> d.findElement(By.cssSelector(".alert-success")).isDisplayed());
            } catch (Exception ignored) {}
        } else {
            // As fallback, click first title and on product page click add to cart
            List<WebElement> titles = driver.findElements(productTitles);
            if (!titles.isEmpty()) {
                titles.get(0).click();
                ProductPage productPage = new ProductPage();
                productPage.addToCartFromProductPage();
            } else {
                throw new RuntimeException("No search results found to add to cart");
            }
        }
    }
}