package tests;

import listeners.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.*;

import utils.SyncHelper;

@Listeners({TestListener.class})
public class ScenarioA {
    private final String baseLoginUrl = "https://demo.opencart.com/index.php?route=account/login";
    private final String email = "nikithsuresh01@gmail.com";
    private final String password = "Password@123";

    @Test
    public void scenarioA_flow() throws Exception {
        LoginPage loginPage = new LoginPage();
        loginPage.open(baseLoginUrl);
        loginPage.login(email, password);
        if (!loginPage.isLoggedIn()) {
            throw new RuntimeException("Login failed in Scenario A");
        }

        HomePage home = new HomePage();
        String[] searches = {"MacBook", "iPhone", "Canon"};
        for (String s : searches) {
            home.search(s);
            SearchResultsPage results = new SearchResultsPage();
            results.addFirstResultToCart();
            System.out.println("Scenario A: Added product from search: " + s);
        }

        home.changeCurrencyToEuro();

        CheckoutPage checkout = new CheckoutPage();
        checkout.open();
        System.out.println("Scenario A: Navigated to Checkout. Waiting for Scenario B to remove an item.");

        String totalBefore = checkout.getTotalOnCheckout();
        double totalBeforeValue = parseAmount(totalBefore);
        System.out.println("Scenario A: Total before waiting: " + totalBefore + " (parsed " + totalBeforeValue + ")");

        boolean signaled = false;
        try {
            signaled = SyncHelper.itemDeletedLatch.await(java.time.Duration.ofSeconds(60).toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (!signaled) {
            throw new RuntimeException("Timeout waiting for Scenario B to delete item");
        }

        System.out.println("Scenario B: Item deleted. Scenario A: Resuming validation...");

        // Use the public helper on CheckoutPage to refresh and wait
        checkout.refreshPage();

        String totalAfter = checkout.getTotalOnCheckout();
        double totalAfterValue = parseAmount(totalAfter);
        System.out.println("Scenario A: Total after deletion: " + totalAfter + " (parsed " + totalAfterValue + ")");

        Assert.assertTrue(totalAfterValue < totalBeforeValue, "Expected total to decrease after Scenario B deleted an item");

        System.out.println("Scenario A: Validation complete. Total decreased as expected.");
    }

    private double parseAmount(String text) {
        if (text == null || text.isEmpty()) return 0.0;
        String cleaned = text.replaceAll("[^\\d,\\.]", "");
        if (cleaned.contains(",") && cleaned.contains(".")) {
            cleaned = cleaned.replaceAll(",", "");
        } else if (cleaned.indexOf(',') > -1 && cleaned.indexOf('.') == -1) {
            cleaned = cleaned.replace(',', '.');
        }
        try {
            return Double.parseDouble(cleaned);
        } catch (Exception e) {
            return 0.0;
        }
    }
}