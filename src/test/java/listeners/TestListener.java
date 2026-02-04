package listeners;

import config.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.*;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TestListener implements ITestListener, ISuiteListener {

    @Override
    public void onTestFailure(ITestResult result) {
        try {
            var driver = DriverFactory.getDriver();
            if (driver != null) {
                byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String fname = "screenshots/" + result.getName() + "_" + ts + ".png";
                File f = new File(fname);
                f.getParentFile().mkdirs();
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(bytes);
                    System.out.println("Saved screenshot: " + f.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        // quit driver for thread
        try {
            DriverFactory.quitDriver();
        } catch (Exception ignored) {}
    }

    // Other methods left as defaults (no-op)
}