package tests;

import listeners.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import utils.SyncHelper;

@Listeners({TestListener.class})
public class ScenarioB {
    private final String baseLoginUrl = "https://demo.opencart.com/index.php?route=account/login";
    private final String email = "nikithsuresh01@gmail.com";
    private final String password = "Password@123";

    @Test
    public void scenarioB_flow() throws Exception {
        LoginPage loginPage = new LoginPage();
        loginPage.open(baseLoginUrl);
        loginPage.login(email, password);
        if (!loginPage.isLoggedIn()) {
            throw new RuntimeException("Login failed in Scenario B");
        }

        CartPage cart = new CartPage();
        cart.openCartDirect();

        int count = cart.getCartItemCount();
        System.out.println("Scenario B: Cart has " + count + " items.");
        Assert.assertEquals(count, 3, "Expected 3 items added by Scenario A (if not, ensure Scenario A completed its adds).");

        // Read first item price before removal (for information)
        String priceText = cart.getFirstItemPriceText();
        SyncHelper.deletedItemPrice.set(priceText != null ? priceText : "");
        System.out.println("Scenario B: About to remove first item with price: " + priceText);

        // Remove one item
        cart.removeFirstItem();

        System.out.println("Scenario B: Item deleted. Signaling Scenario A to resume...");
        // Signal Scenario A
        SyncHelper.itemDeletedLatch.countDown();
    }
}