package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * WarrantyPage — trang tra cứu bảo hành (/warranty/lookup/) và kết quả (/warranty/detail/<serial>/).
 *
 * Locators từ warranty/lookup.html:
 *   - input[name='q'] → ô nhập serial/SĐT
 *   - button[type='submit'].btn-minimal → nút "Kiểm tra thông tin"
 *   - .results-list → danh sách kết quả
 *   - .result-item → từng kết quả
 *
 * Locators từ warranty/detail.html:
 *   - .status-header → trạng thái bảo hành
 *   - .info-item → từng thông tin (serial, sản phẩm, chủ sở hữu...)
 *   - .timeline-item → từng lịch sử bảo trì
 */
public class WarrantyPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Lookup page
    // ----------------------------------------------------------------
    private final By txtSearch       = By.cssSelector("input[name='q']");
    private final By btnSearch       = By.cssSelector("button[type='submit'].btn-minimal");
    private final By rowResults      = By.cssSelector(".result-item");
    private final By lblResultSerial = By.cssSelector(".result-item div:first-child div:first-child");

    // ----------------------------------------------------------------
    // Locators — Detail page
    // ----------------------------------------------------------------
    private final By lblStatus       = By.cssSelector(".status-header div:last-child");
    private final By rowInfoItems    = By.cssSelector(".info-item");
    private final By rowTimeline     = By.cssSelector(".timeline-item");
    private final By lblEmptyHistory = By.cssSelector(".empty-state h4");
    private final By lnkBackToLookup = By.cssSelector("a[href*='warranty']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang tra cứu bảo hành. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/warranty/lookup/");
    }

    /** Mở trang kết quả bảo hành theo serial. */
    public void openDetail(String serial) {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/warranty/detail/" + serial + "/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Nhập từ khóa và click tìm kiếm. */
    public void search(String query) {
        DriverManager.getDriver().findElement(txtSearch).clear();
        DriverManager.getDriver().findElement(txtSearch).sendKeys(query);
        DriverManager.getDriver().findElement(btnSearch).click();
    }

    /** Click vào kết quả đầu tiên trong danh sách. */
    public void clickFirstResult() {
        List<WebElement> results = DriverManager.getDriver().findElements(rowResults);
        if (!results.isEmpty()) {
            results.get(0).click();
        }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số kết quả tìm kiếm. */
    public int getResultCount() {
        return DriverManager.getDriver().findElements(rowResults).size();
    }

    /** Lấy trạng thái bảo hành (ĐANG BẢO HÀNH / CHỜ KÍCH HOẠT). */
    public String getWarrantyStatus() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblStatus));
            return DriverManager.getDriver().findElement(lblStatus).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Đếm số lịch sử bảo trì. */
    public int getMaintenanceLogCount() {
        return DriverManager.getDriver().findElements(rowTimeline).size();
    }

    /** Kiểm tra có hiển thị "Chưa có lịch sử bảo trì" không. */
    public boolean isEmptyHistory() {
        return !DriverManager.getDriver().findElements(lblEmptyHistory).isEmpty();
    }

    /** Kiểm tra đang ở trang lookup không. */
    public boolean isOnLookupPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/warranty/lookup/");
    }

    /** Kiểm tra đang ở trang detail không. */
    public boolean isOnDetailPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/warranty/detail/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
