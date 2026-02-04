package pages;

import org.openqa.selenium.By;

public class CheckoutPage extends BasePage {
    private final By checkoutHeader = By.cssSelector("#content h1");

    public void open() {
        driver.get("https://demo.opencart.com/index.php?route=checkout/checkout");
        waitForPageLoad();
    }

    public String getHeader() {
        return getText(checkoutHeader);
    }

    public String getTotalOnCheckout() {
        // Try to find total on checkout summary if present
        try {
            return getText(By.cssSelector(".table.table-bordered tfoot tr:last-child td:last-child"));
        } catch (Exception e) {
            // fallback to reading cart totals
            CartPage cp = new CartPage();
            cp.openCartDirect();
            return cp.getCartTotalText();
        }
    }
}