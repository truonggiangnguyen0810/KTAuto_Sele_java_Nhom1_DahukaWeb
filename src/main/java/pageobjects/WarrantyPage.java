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
 * WarrantyPage — trang tra cứu bảo hành.
 *
 * URL: /warranty/  (duy nhất, dùng GET param ?q= để tìm kiếm)
 * Template: warranty/warranty.html
 *
 * Locators — Form tìm kiếm:
 *   - input[name='q']            → ô nhập mã đơn hàng
 *   - button[type='submit'].btn-minimal → nút "TRA CỨU NGAY"
 *
 * Locators — Kết quả (hiển thị inline trên cùng trang):
 *   - .warranty-results          → container kết quả (chỉ có khi có kết quả)
 *   - .warranty-order-group      → từng nhóm đơn hàng
 *   - .order-code-value          → mã đơn hàng trong kết quả
 *   - .warranty-result-item-card → từng sản phẩm trong kết quả
 *   - .item-name                 → tên sản phẩm
 *   - .date-expiry               → ngày hết hạn bảo hành
 */
public class WarrantyPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Form tìm kiếm
    // ----------------------------------------------------------------
    private final By txtSearch       = By.cssSelector("input[name='q']");
    private final By btnSearch       = By.cssSelector("button[type='submit'].btn-minimal");

    // ----------------------------------------------------------------
    // Locators — Kết quả tìm kiếm (inline trên cùng trang)
    // ----------------------------------------------------------------
    private final By divResults      = By.cssSelector(".warranty-results");
    private final By rowOrderGroups  = By.cssSelector(".warranty-order-group");
    private final By rowResultItems  = By.cssSelector(".warranty-result-item-card");
    private final By lblOrderCode    = By.cssSelector(".order-code-value");
    private final By lblItemName     = By.cssSelector(".item-name");
    private final By lblDateExpiry   = By.cssSelector(".date-expiry");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang tra cứu bảo hành. URL: /warranty/ */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/warranty/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /**
     * Nhập từ khóa vào ô tìm kiếm và submit.
     * Nếu query rỗng → browser validation (required) ngăn submit.
     */
    public void search(String query) {
        WebElement input = DriverManager.getDriver().findElement(txtSearch);
        input.clear();
        if (!query.isEmpty()) {
            input.sendKeys(query);
        }
        DriverManager.getDriver().findElement(btnSearch).click();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Kiểm tra có kết quả tìm kiếm không (.warranty-results tồn tại). */
    public boolean hasResults() {
        return !DriverManager.getDriver().findElements(divResults).isEmpty();
    }

    /** Đếm số nhóm đơn hàng trong kết quả. */
    public int getResultGroupCount() {
        return DriverManager.getDriver().findElements(rowOrderGroups).size();
    }

    /** Đếm số sản phẩm trong kết quả. */
    public int getResultItemCount() {
        return DriverManager.getDriver().findElements(rowResultItems).size();
    }

    /** Lấy mã đơn hàng đầu tiên trong kết quả. */
    public String getFirstOrderCode() {
        List<WebElement> codes = DriverManager.getDriver().findElements(lblOrderCode);
        return codes.isEmpty() ? "" : codes.get(0).getText().trim();
    }

    /** Kiểm tra đang ở trang warranty không. */
    public boolean isOnWarrantyPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/warranty/");
    }

    /**
     * Lấy validation message HTML5 của ô tìm kiếm (khi để trống).
     * Browser sẽ hiển thị "Vui lòng điền vào trường này" khi field required bị trống.
     */
    public String getSearchValidationMessage() {
        try {
            WebElement input = DriverManager.getDriver().findElement(txtSearch);
            return (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", input);
        } catch (Exception e) {
            return "";
        }
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
