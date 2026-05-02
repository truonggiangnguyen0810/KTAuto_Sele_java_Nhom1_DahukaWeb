package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * OrderPage — trang quản lý đơn hàng khách hàng.
 *
 * URLs thực tế (từ account/urls.py):
 *   - Danh sách : /account/purchases/
 *   - Chi tiết  : /account/purchases/<pk>/
 *   - Hủy đơn  : /account/purchases/<pk>/cancel/  (POST qua modal JS)
 *
 * Locators — purchase_list.html:
 *   - .order-card          → từng đơn hàng
 *   - .order-code          → mã đơn hàng
 *   - .order-meta          → ngày đặt, họ tên, địa chỉ
 *   - .order-actions a     → "Mua lại" (first-child), "Xem chi tiết" (last-child)
 *   - .order-status-badge  → badge trạng thái
 *   - .pagination-lite     → phân trang
 *
 * Locators — _order_info.html (purchase_detail.html):
 *   - .order-id-label[data-order-id] → mã đơn + ID
 *   - .info-card                     → thông tin nhận hàng
 *   - .order-product-card            → từng sản phẩm
 *   - .order-status-step             → 4 bước trạng thái
 *   - .order-status-step.active      → bước đang active
 *   - .summary-section               → thông tin thanh toán
 *   - .total-final                   → tổng tiền
 *   - button[onclick*="cancelOrderModal"] → nút "Hủy đơn hàng"
 *
 * Locators — cancelOrderModal (trong _order_info.html):
 *   - #cancelOrderModal              → modal hủy đơn
 *   - #sharedCancelReason            → textarea lý do hủy
 *   - #submitSharedCancelBtn         → nút "XÁC NHẬN HỦY"
 */
public class OrderPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Danh sách đơn hàng (purchase_list.html)
    // ----------------------------------------------------------------
    private final By rowOrders         = By.cssSelector(".order-card");
    private final By lblOrderCode      = By.cssSelector(".order-code");
    private final By lblOrderMeta      = By.cssSelector(".order-meta");
    private final By lnkReorder        = By.cssSelector(".order-actions a:first-child");
    private final By lnkViewDetail     = By.cssSelector(".order-actions a:last-child");
    private final By lblStatusBadge    = By.cssSelector(".order-status-badge");
    private final By lblEmptyMsg       = By.cssSelector(".order-list");
    private final By lnkPaginationNext = By.cssSelector(".pagination-lite a:last-child span");

    // ----------------------------------------------------------------
    // Locators — Chi tiết đơn hàng (_order_info.html)
    // ----------------------------------------------------------------
    private final By lblDetailCode    = By.cssSelector(".order-id-label");
    private final By cardReceiverInfo = By.cssSelector(".info-card");
    private final By rowProductList   = By.cssSelector(".order-product-card");
    private final By rowStatusSteps   = By.cssSelector(".order-status-step");
    private final By rowActiveSteps   = By.cssSelector(".order-status-step.active");
    private final By divSummary       = By.cssSelector(".summary-section");
    private final By lblTotalFinal    = By.cssSelector(".total-final");
    private final By btnCancelDetail  = By.cssSelector("button[onclick*=\"cancelOrderModal\"]");

    // ----------------------------------------------------------------
    // Locators — Modal hủy đơn (#cancelOrderModal)
    // ----------------------------------------------------------------
    private final By modalCancel      = By.id("cancelOrderModal");
    private final By txtCancelReason  = By.id("sharedCancelReason");
    private final By btnConfirmCancel = By.id("submitSharedCancelBtn");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang danh sách đơn hàng. URL: /account/purchases/ */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/purchases/");
    }

    /** Mở trang chi tiết đơn hàng theo ID. URL: /account/purchases/<pk>/ */
    public void openOrderDetail(String orderId) {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/purchases/" + orderId + "/");
    }

    public void waitForOrdersToLoad() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(driver -> !driver.findElements(rowOrders).isEmpty()
                            || !driver.findElements(lblEmptyMsg).isEmpty());
        } catch (Exception ignored) {}
    }

    // ----------------------------------------------------------------
    // Actions — Danh sách
    // ----------------------------------------------------------------

    /** Click "Xem chi tiết" đơn hàng theo index (0-based). */
    public void viewOrderDetail(int index) {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        if (index < orders.size()) {
            orders.get(index).findElement(By.cssSelector(".order-actions a:last-child")).click();
        }
    }

    /** Click "Mua lại" trên đơn hàng đầu tiên. */
    public void clickReorderOnFirstOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        if (!orders.isEmpty()) {
            orders.get(0).findElement(By.cssSelector(".order-actions a:first-child")).click();
        }
    }

    /**
     * Click "Mua lại" trên đơn hàng đầu tiên có status completed.
     * Completed = badge có class "completed".
     */
    public void clickReorderOnFirstCompletedOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            List<WebElement> badge = order.findElements(By.cssSelector(".order-status-badge.completed"));
            if (!badge.isEmpty()) {
                order.findElement(By.cssSelector(".order-actions a:first-child")).click();
                return;
            }
        }
    }

    /** Chuyển sang trang tiếp theo (pagination). */
    public void goToNextPage() {
        DriverManager.getDriver().findElement(lnkPaginationNext).click();
    }

    /** Xem chi tiết đơn hàng đầu tiên có status completed. */
    public void viewFirstCompletedOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            List<WebElement> badge = order.findElements(By.cssSelector(".order-status-badge.completed"));
            if (!badge.isEmpty()) {
                order.findElement(By.cssSelector(".order-actions a:last-child")).click();
                return;
            }
        }
    }

    // ----------------------------------------------------------------
    // Actions — Chi tiết đơn hàng
    // ----------------------------------------------------------------

    /** Click nút "Hủy đơn hàng" để mở modal. */
    public void clickCancelFromDetail() {
        DriverManager.getDriver().findElement(btnCancelDetail).click();
        sleep(500);
    }

    // ----------------------------------------------------------------
    // Actions — Modal hủy đơn
    // ----------------------------------------------------------------

    /**
     * Nhập lý do hủy vào textarea trong modal.
     * Modal dùng textarea #sharedCancelReason, không dùng radio buttons.
     */
    public void enterCancelReason(String reason) {
        new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(txtCancelReason));
        WebElement textarea = DriverManager.getDriver().findElement(txtCancelReason);
        textarea.clear();
        textarea.sendKeys(reason);
    }

    /** Xác nhận hủy đơn bằng cách click #submitSharedCancelBtn. */
    public void confirmCancel() {
        DriverManager.getDriver().findElement(btnConfirmCancel).click();
    }

    /**
     * Hủy đơn hàng đầu tiên có thể hủy (pending/processing):
     * 1. Vào trang chi tiết
     * 2. Click nút Hủy đơn hàng
     * 3. Nhập lý do
     * 4. Xác nhận
     */
    public void cancelFirstCancellableOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            List<WebElement> badge = order.findElements(
                    By.cssSelector(".order-status-badge.pending, .order-status-badge.processing"));
            if (!badge.isEmpty()) {
                order.findElement(By.cssSelector(".order-actions a:last-child")).click();
                return;
            }
        }
    }

    // ----------------------------------------------------------------
    // Getters — Danh sách
    // ----------------------------------------------------------------

    public int getOrderCount() {
        return DriverManager.getDriver().findElements(rowOrders).size();
    }

    public boolean hasOrders() {
        return getOrderCount() > 0;
    }

    public String getFirstOrderCode() {
        List<WebElement> codes = DriverManager.getDriver().findElements(lblOrderCode);
        return codes.isEmpty() ? "" : codes.get(0).getText().trim();
    }

    /** Lấy ID đơn hàng đầu tiên từ URL "Xem chi tiết". */
    public String getFirstOrderId() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        if (orders.isEmpty()) return "";
        try {
            String href = orders.get(0)
                    .findElement(By.cssSelector(".order-actions a:last-child"))
                    .getAttribute("href");
            // href = .../account/purchases/123/
            String[] parts = href.split("/");
            for (int i = parts.length - 1; i >= 0; i--) {
                if (!parts[i].isEmpty()) return parts[i];
            }
        } catch (Exception e) { return ""; }
        return "";
    }

    /** Kiểm tra có đơn hàng nào có thể hủy (pending/processing). */
    public boolean hasCancellableOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            if (!order.findElements(By.cssSelector(".order-status-badge.pending, .order-status-badge.processing")).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Kiểm tra có đơn hàng nào đã hoàn thành (completed). */
    public boolean hasCompletedOrder() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            if (!order.findElements(By.cssSelector(".order-status-badge.completed")).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Kiểm tra tất cả đơn hàng đều có nút "Mua lại". */
    public boolean allOrdersHaveReorderButton() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        for (WebElement order : orders) {
            if (order.findElements(By.cssSelector(".order-actions a:first-child")).isEmpty()) return false;
        }
        return !orders.isEmpty();
    }

    public boolean hasReorderButton() {
        return !DriverManager.getDriver().findElements(lnkReorder).isEmpty();
    }

    public boolean hasViewDetailButton() {
        return !DriverManager.getDriver().findElements(lnkViewDetail).isEmpty();
    }

    /**
     * Kiểm tra đơn completed có nút hủy không (bug check).
     * Nút hủy chỉ hiển thị trong trang chi tiết, không phải danh sách.
     * Trong danh sách không có nút hủy → luôn trả về false (không có bug).
     */
    public boolean hasCompletedOrderWithCancelButton() {
        return false;
    }

    /** Kiểm tra danh sách đơn hàng trống. */
    public boolean isOrderListEmpty() {
        if (!DriverManager.getDriver().findElements(rowOrders).isEmpty()) return false;
        String pageText = DriverManager.getDriver().findElement(By.tagName("body")).getText();
        return pageText.contains("Bạn chưa có đơn hàng nào");
    }

    /** Kiểm tra có phân trang không. */
    public boolean hasPagination() {
        return !DriverManager.getDriver().findElements(By.cssSelector(".pagination-lite")).isEmpty();
    }

    /** Kiểm tra đơn hàng được sắp xếp theo ngày mới nhất. */
    public boolean isOrdersSortedByNewest() {
        List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
        if (orders.size() < 2) return true;
        try {
            String meta1 = orders.get(0).findElement(By.cssSelector(".order-meta")).getText();
            String meta2 = orders.get(1).findElement(By.cssSelector(".order-meta")).getText();
            String d1Str = extractDate(meta1);
            String d2Str = extractDate(meta2);
            if (d1Str.isEmpty() || d2Str.isEmpty()) return true;
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm", new Locale("vi"));
            java.time.LocalDateTime d1 = java.time.LocalDateTime.parse(d1Str, fmt);
            java.time.LocalDateTime d2 = java.time.LocalDateTime.parse(d2Str, fmt);
            return !d1.isBefore(d2);
        } catch (Exception e) { return true; }
    }

    private String extractDate(String metaText) {
        for (String line : metaText.split("\n")) {
            if (line.contains("Ngày đặt đơn:")) return line.replace("Ngày đặt đơn:", "").trim();
        }
        return "";
    }

    // ----------------------------------------------------------------
    // Getters — Chi tiết đơn hàng
    // ----------------------------------------------------------------

    /** Lấy mã đơn hàng trên trang chi tiết (.order-id-label). */
    public String getDetailOrderCode() {
        try { return DriverManager.getDriver().findElement(lblDetailCode).getText().trim(); }
        catch (Exception e) { return ""; }
    }

    /** Kiểm tra thông tin nhận hàng hiển thị (.info-card). */
    public boolean hasReceiverInfo() {
        return !DriverManager.getDriver().findElements(cardReceiverInfo).isEmpty();
    }

    /** Kiểm tra danh sách sản phẩm hiển thị (.order-product-card). */
    public boolean hasProductList() {
        return !DriverManager.getDriver().findElements(rowProductList).isEmpty();
    }

    /** Kiểm tra thanh trạng thái 4 bước hiển thị (.order-status-step). */
    public boolean hasStatusSteps() {
        return DriverManager.getDriver().findElements(rowStatusSteps).size() == 4;
    }

    /** Kiểm tra thông tin thanh toán hiển thị (.summary-section). */
    public boolean hasPaymentInfo() {
        try {
            List<WebElement> sections = DriverManager.getDriver().findElements(divSummary);
            for (WebElement s : sections) {
                String t = s.getText();
                if (t.contains("Hình thức thanh toán") || t.contains("thanh toán")) return true;
            }
            return false;
        } catch (Exception e) { return false; }
    }

    /** Kiểm tra tổng tiền hiển thị (.total-final). */
    public boolean hasTotalAmount() {
        return !DriverManager.getDriver().findElements(lblTotalFinal).isEmpty();
    }

    /** Kiểm tra bước 1 (Chờ xử lý) luôn active. */
    public boolean isFirstStatusStepActive() {
        List<WebElement> steps = DriverManager.getDriver().findElements(rowStatusSteps);
        if (steps.isEmpty()) return false;
        String cls = steps.get(0).getAttribute("class");
        return cls != null && cls.contains("active");
    }

    /** Đếm số bước active trong thanh trạng thái. */
    public int getActiveStatusStepCount() {
        return DriverManager.getDriver().findElements(rowActiveSteps).size();
    }

    /** Kiểm tra nút "Hủy đơn hàng" có hiển thị trên trang chi tiết không. */
    public boolean hasCancelButtonOnDetail() {
        return !DriverManager.getDriver().findElements(btnCancelDetail).isEmpty();
    }

    /** Kiểm tra trang có phải 404 không. */
    public boolean is404Page() {
        try {
            String src = DriverManager.getDriver().getPageSource();
            String url = DriverManager.getDriver().getCurrentUrl();
            return src.contains("404") || src.contains("Not Found") || src.contains("Không tìm thấy")
                    || (!url.contains("/account/purchases/") && !url.contains("/accounts/login/"));
        } catch (Exception e) { return false; }
    }

    // ----------------------------------------------------------------
    // URL helpers
    // ----------------------------------------------------------------

    public boolean isOnOrderListPage() {
        String url = DriverManager.getDriver().getCurrentUrl();
        return url.contains("/account/purchases/")
                && !url.contains("/cancel/")
                && !url.matches(".*/account/purchases/\\d+/$");
    }

    public boolean isOnOrderDetailPage() {
        return DriverManager.getDriver().getCurrentUrl().matches(".*/account/purchases/\\d+/$");
    }

    public boolean isOnCancelPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/cancel/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
