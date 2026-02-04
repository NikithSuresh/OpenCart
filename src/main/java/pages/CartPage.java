package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class CartPage extends BasePage {
    private final By cartRows = By.cssSelector("table.table tbody tr");
    private final By cartTotal = By.cssSelector("#content .table-bordered tfoot tr:last-child td:last-child");
    private final By removeButtons = By.cssSelector("button[data-original-title='Remove']");

    private final By cartItemNameInRow = By.cssSelector("td:nth-child(2) a"); // product name link in row
    private final By cartItemPriceInRow = By.cssSelector("td:nth-child(5)"); // price column (may vary)

    public void openCartDirect() {
        driver.get("https://demo.opencart.com/index.php?route=checkout/cart");
        waitForPageLoad();
    }

    public int getCartItemCount() {
        waitForPageLoad();
        List<WebElement> rows = driver.findElements(cartRows);
        return rows.size();
    }

    public String getFirstItemPriceText() {
        waitForPageLoad();
        List<WebElement> rows = driver.findElements(cartRows);
        if (rows.isEmpty()) return "";
        WebElement priceEl = rows.get(0).findElement(cartItemPriceInRow);
        return priceEl.getText().trim();
    }

    public String getCartTotalText() {
        try {
            return getText(cartTotal);
        } catch (Exception e) {
            // Sometimes the selector differs; try a more generic totals selector
            try {
                return getText(By.cssSelector("#content .table-bordered .text-right:last-child"));
            } catch (Exception ex) {
                throw new RuntimeException("Unable to fetch cart total text");
            }
        }
    }

    public void removeFirstItem() {
        waitForPageLoad();
        List<WebElement> btns = driver.findElements(removeButtons);
        if (btns.isEmpty()) {
            // alternative: look for remove links in rows
            List<WebElement> rows = driver.findElements(cartRows);
            if (!rows.isEmpty()) {
                WebElement row = rows.get(0);
                row.findElement(By.cssSelector("button[data-original-title]")).click();
            } else {
                throw new RuntimeException("No cart items found to remove");
            }
        } else {
            btns.get(0).click();
        }
        // wait for page update
        waitForPageLoad();
        try {
            wait.until(d -> getCartItemCount() < 3); // expecting decrease
        } catch (Exception ignored) {}
    }
}