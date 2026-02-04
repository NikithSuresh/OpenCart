package pages;

import org.openqa.selenium.By;

public class ProductPage extends BasePage {
    private final By addToCartBtn = By.id("button-cart");

    public void addToCartFromProductPage() {
        click(addToCartBtn);
        // wait for success alert
        try {
            wait.until(d -> d.findElement(By.cssSelector(".alert-success")).isDisplayed());
        } catch (Exception ignored) {}
    }
}