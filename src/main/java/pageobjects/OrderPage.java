package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * OrderPage — trang quản lý đơn hàng (/account/orders/).
 *
 * Locators từ orders.html:
 *   - .order-card → từng đơn hàng
 *   - .order-code → mã đơn hàng
 *   - .order-cancel → link "Hủy đơn"
 *   - .order-actions a:last-child → link "Xem chi tiết"
 *   - .order-total strong → tổng tiền
 *
 * Locators từ order_detail.html:
 *   - .order-view-code → mã đơn hàng
 *   - .order-status-step.active → trạng thái hiện tại
 *   - a.account-btn-dark.order-cancel-link → nút "Hủy đơn hàng"
 *
 * Locators từ cancel_order.html:
 *   - input[name='cancel_reason_choice'] → radio lý do hủy
 *   - #id_cancel_reason → textarea lý do khác
 *   - button.account-btn-dark[type='submit'] → nút "Xác nhận hủy đơn"
 */
public class OrderPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Danh sách đơn hàng
    // ----------------------------------------------------------------
    private final By rowOrders        = By.cssSelector(".order-card");
    private final By lblOrderCode     = By.cssSelector(".order-code");
    private final By lnkCancelOrder   = By.cssSelector(".order-cancel");
    private final By lnkViewDetail    = By.cssSelector(".order-actions a:last-child");
    private final By lblEmptyOrders   = By.cssSelector(".account-card");
    private final By lblOrderStatus   = By.cssSelector(".order-status, .order-state, .status");
    private final By lblOrderTotal    = By.cssSelector(".order-total strong");

    // ----------------------------------------------------------------
    // Locators — Chi tiết đơn hàng
    // ----------------------------------------------------------------
    private final By lblDetailCode    = By.cssSelector(".order-view-code");
    private final By lnkCancelDetail  = By.cssSelector("a.account-btn-dark.order-cancel-link");
    private final By rowStatusSteps   = By.cssSelector(".order-status-step.active");

    // ----------------------------------------------------------------
    // Locators — Hủy đơn hàng
    // ----------------------------------------------------------------
    private final By rdoCancelReasons = By.cssSelector("input[name='cancel_reason_choice']");
    private final By txtCancelReason  = By.id("id_cancel_reason");
    private final By btnConfirmCancel = By.cssSelector("button.account-btn-dark[type='submit']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang danh sách đơn hàng. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/account/orders/");
    }

    /** Đợi danh sách đơn hàng hoặc trạng thái trống hiển thị. */
    public void waitForOrdersToLoad() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(driver -> !driver.findElements(rowOrders).isEmpty()
                            || !driver.findElements(lblEmptyOrders).isEmpty());
        } catch (Exception ignored) {
        }
    }

    // ----------------------------------------------------------------
    // Actions — Danh sách
    // ----------------------------------------------------------------

    /** Click "Xem chi tiết" đơn hàng theo index (0-based). */
    public void viewOrderDetail(int index) {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        if (index < orders.size()) {
            orders.get(index).findElement(lnkViewDetail).click();
        }
    }

    /** Click "Hủy đơn" đơn hàng đầu tiên có thể hủy. */
    public void cancelFirstCancellableOrder() {
        List<WebElement> cancelLinks = DriverManager.getDriver().findElements(lnkCancelOrder);
        if (!cancelLinks.isEmpty()) {
            cancelLinks.get(0).click();
        }
    }

    // ----------------------------------------------------------------
    // Actions — Chi tiết đơn hàng
    // ----------------------------------------------------------------

    /** Click nút "Hủy đơn hàng" trên trang chi tiết. */
    public void clickCancelFromDetail() {
        DriverManager.getDriver().findElement(lnkCancelDetail).click();
    }

    // ----------------------------------------------------------------
    // Actions — Trang hủy đơn
    // ----------------------------------------------------------------

    /** Chọn lý do hủy theo index (0-based). */
    public void selectCancelReason(int index) {
        List<WebElement> radios = DriverManager.getDriver().findElements(rdoCancelReasons);
        if (index < radios.size()) {
            radios.get(index).click();
        }
    }

    /** Nhập lý do hủy tùy chỉnh. */
    public void enterCancelReason(String reason) {
        DriverManager.getDriver().findElement(txtCancelReason).clear();
        DriverManager.getDriver().findElement(txtCancelReason).sendKeys(reason);
    }

    /** Xác nhận hủy đơn. */
    public void confirmCancel() {
        DriverManager.getDriver().findElement(btnConfirmCancel).click();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số đơn hàng hiển thị. */
    public int getOrderCount() {
        return DriverManager.getDriver().findElements(rowOrders).size();
    }

    /** Kiểm tra danh sách đơn hàng có ít nhất 1 đơn hay không. */
    public boolean hasOrders() {
        return getOrderCount() > 0;
    }

    /** Lấy mã đơn hàng đầu tiên. */
    public String getFirstOrderCode() {
        List<WebElement> codes = DriverManager.getDriver().findElements(lblOrderCode);
        return codes.isEmpty() ? "" : codes.get(0).getText().trim();
    }

    /** Lấy trạng thái của đơn hàng đầu tiên nếu có. */
    public String getFirstOrderStatus() {
        List<WebElement> statuses = DriverManager.getDriver().findElements(lblOrderStatus);
        return statuses.isEmpty() ? "" : statuses.get(0).getText().trim();
    }

    /** Lấy text của trạng thái active trên trang chi tiết đơn hàng. */
    public String getActiveOrderStatusText() {
        List<WebElement> statuses = DriverManager.getDriver().findElements(rowStatusSteps);
        return statuses.isEmpty() ? "" : statuses.get(0).getText().trim();
    }

    /** Lấy tổng tiền của đơn hàng đầu tiên nếu có. */
    public String getFirstOrderTotal() {
        List<WebElement> totals = DriverManager.getDriver().findElements(lblOrderTotal);
        return totals.isEmpty() ? "" : totals.get(0).getText().trim();
    }

    /** Kiểm tra có đơn hàng nào có thể hủy không. */
    public boolean hasCancellableOrder() {
        return DriverManager.getDriver().findElements(lnkCancelOrder).size() > 0;
    }

    /** Lấy mã đơn hàng trên trang chi tiết. */
    public String getDetailOrderCode() {
        try {
            return DriverManager.getDriver().findElement(lblDetailCode).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnOrderListPage() {
        String url = DriverManager.getDriver().getCurrentUrl();
        return url.contains("/account/orders/")
                && !url.contains("/cancel/")
                && !url.matches(".*/account/orders/\\d+/$");
    }

    public boolean isOnOrderDetailPage() {
        return DriverManager.getDriver().getCurrentUrl().matches(".*/account/orders/\\d+/$");
    }

    public boolean isOnCancelPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/cancel/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
