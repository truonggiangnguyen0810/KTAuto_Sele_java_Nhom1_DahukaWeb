package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * HomePage — trang chủ DAHUKA (/).
 */
public class HomePage extends GeneralPage {

    /**
     * Mở trang chủ. Tự động bypass trang cảnh báo ngrok nếu xuất hiện.
     */
    public void open() {
        WebDriver driver = DriverManager.getDriver();
        driver.get(Constant.BASE_URL);

        // Bypass ngrok warning page nếu xuất hiện
        try {
            List<?> visitBtn = driver.findElements(
                    By.xpath("//button[normalize-space()='Visit Site']"));
            if (!visitBtn.isEmpty()) {
                driver.findElement(
                        By.xpath("//button[normalize-space()='Visit Site']")).click();
                new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.urlContains("dahuka"));
            }
        } catch (Exception ignored) {
            // Không có trang warning → tiếp tục bình thường
        }
    }
}
