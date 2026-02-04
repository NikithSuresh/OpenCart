package pages;

import org.openqa.selenium.By;

public class LoginPage extends BasePage {
    private final By emailInput = By.id("input-email");
    private final By passwordInput = By.id("input-password");
    private final By loginBtn = By.cssSelector("input[value='Login']");
    private final By accountHeader = By.cssSelector("#content h2"); // "My Account" sections

    public void open(String url) {
        driver.get(url);
        waitForPageLoad();
    }

    public void login(String email, String password) {
        // Detect potential human verification - looking for keywords used by site
        if (isElementPresent(By.xpath("//*[contains(text(),'verify') or contains(text(),'human') or contains(@class,'h-captcha')]"))) {
            System.out.println("Human verification detected. Please solve it in the browser, then press ENTER in console to continue...");
            try {
                System.in.read();
            } catch (Exception ignored) {}
        }

        type(emailInput, email);
        type(passwordInput, password);
        click(loginBtn);
        waitForPageLoad();
    }

    public boolean isLoggedIn() {
        try {
            return getText(accountHeader).toLowerCase().contains("account") || getText(accountHeader).toLowerCase().contains("my account");
        } catch (Exception e) {
            return false;
        }
    }
}