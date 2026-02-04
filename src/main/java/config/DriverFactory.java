//package config;
//
//import io.github.bonigarcia.wdm.WebDriverManager;
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.chrome.ChromeDriver;
//import org.openqa.selenium.chrome.ChromeOptions;
//
//public class DriverFactory {
//    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
//
//    public static WebDriver getDriver() {
//        if (tlDriver.get() == null) {
//            setupDriver();
//        }
//        return tlDriver.get();
//    }
//
//    private static void setupDriver() {
//        WebDriverManager.chromedriver().setup();
//        ChromeOptions options = new ChromeOptions();
//        options.addArguments("--start-maximized");
//        // You can add a user-data-dir to persist cookies between runs if desired:
//        // options.addArguments("user-data-dir=./chrome-profiles/profile-" + Thread.currentThread().getId());
//        WebDriver driver = new ChromeDriver(options);
//        tlDriver.set(driver);
//    }
//
//    public static void quitDriver() {
//        WebDriver driver = tlDriver.get();
//        if (driver != null) {
//            driver.quit();
//            tlDriver.remove();
//        }
//    }
//}
package config;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe DriverFactory with anti-bot/stealth improvements:
 * - Option to reuse an existing Chrome profile (user-data-dir) that already passed verification.
 * - Adds ChromeOptions to reduce automation flags.
 * - Injects a small "stealth" script via CDP to redefine navigator.webdriver and other properties
 *   BEFORE any page scripts run (using executeCdpCommand).
 *
 * Notes:
 * - Do NOT run two Chrome instances pointing to the SAME profile folder concurrently.
 * - If you want to avoid modifying your main Chrome profile, create a copy of the profile folder and point userDataDir to that copy.
 * - Avoid headless mode (makes the challenge more likely).
 */
public class DriverFactory {
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    // If you want to reuse a Chrome profile that already solved Cloudflare, set this to that folder.
    // Example (Windows): "C:\\Users\\Nikith\\AppData\\Local\\Google\\Chrome\\User Data\\Profile 2"
    // Example (Linux/Mac): "/home/nikith/.config/google-chrome/Profile 1"
    // Leave null to not reuse a profile.
    private static final String userDataDir = null; // <-- put path string here if you want to reuse profile

    public static WebDriver getDriver() {
        if (tlDriver.get() == null) {
            setupDriver();
        }
        return tlDriver.get();
    }

    private static void setupDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // Avoid headless
        // options.addArguments("--headless=new"); // DON'T use headless if trying to bypass challenge

        // Typical flags to reduce automation fingerprint
        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        // Optional: reuse existing profile to keep cookies and local storage
        if (userDataDir != null && !userDataDir.isEmpty()) {
            options.addArguments("user-data-dir=" + userDataDir);
        }

        // Optional prefs; keep them minimal
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        ChromeDriver driver = new ChromeDriver(options);

        // Inject stealth script so navigator.webdriver is undefined and some other properties look real.
        // This runs before any page script (works for Selenium 4+ with ChromeDriver).
        String stealthJs = "(() => {\n" +
                "  try {\n" +
                "    // navigator.webdriver\n" +
                "    Object.defineProperty(navigator, 'webdriver', {get: () => undefined});\n" +
                "    // window.chrome\n" +
                "    window.chrome = window.chrome || {runtime: {}};\n" +
                "    // permissions\n" +
                "    const originalQuery = window.navigator.permissions.query;\n" +
                "    window.navigator.permissions.__proto__.query = (parameters) => (\n" +
                "      parameters.name === 'notifications' ? Promise.resolve({ state: Notification.permission }) : originalQuery(parameters)\n" +
                "    );\n" +
                "    // plugins & languages\n" +
                "    Object.defineProperty(navigator, 'plugins', {get: () => [1,2,3,4,5]});\n" +
                "    Object.defineProperty(navigator, 'languages', {get: () => ['en-US', 'en']});\n" +
                "  } catch (e) { /* ignore */ }\n" +
                "})();";

        Map<String, Object> params = new HashMap<>();
        params.put("source", stealthJs);
        try {
            driver.executeCdpCommand("Page.addScriptToEvaluateOnNewDocument", params);
        } catch (Exception e) {
            System.out.println("Warning: could not inject stealth script: " + e.getMessage());
        }

        tlDriver.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = tlDriver.get();
        if (driver != null) {
            driver.quit();
            tlDriver.remove();
        }
    }
}