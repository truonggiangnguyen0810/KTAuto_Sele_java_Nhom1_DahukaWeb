package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * CartPage — trang giỏ hàng (/cart/).
 *
 * Locators từ cart.html:
 *   - .cart-item → từng sản phẩm trong giỏ
 *   - .cart-item h3 → tên sản phẩm
 *   - .qty-input → ô số lượng
 *   - .qty-btn.minus → nút giảm/xóa
 *   - .qty-btn.plus → nút tăng
 *   - .total-price → tổng tiền
 *   - .empty-cart-msg → thông báo giỏ trống
 *   - button.btn-green (TIẾN HÀNH THANH TOÁN) → nút checkout
 *   - #couponCodeInput → ô nhập mã giảm giá
 *   - #cartCheckoutForm button → nút đặt hàng
 */
public class CartPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By rowCartItems     = By.cssSelector(".cart-item");
    private final By lblTotalPrice    = By.cssSelector(".total-price");
    private final By lblEmptyCart     = By.cssSelector(".empty-cart-msg");
    private final By btnShopNow       = By.cssSelector(".empty-cart-msg a.btn-green, .empty-cart-msg a[href*='catalog']");
    private final By btnCheckout      = By.cssSelector("#cartCheckoutForm button[type='submit'], #cartCheckoutForm .btn-green, button.btn-green");
    private final By txtCoupon        = By.id("couponCodeInput");
    private final By btnApplyCoupon   = By.cssSelector("#couponForm button[type='submit']");
    private final By qtyInput         = By.cssSelector(".qty-input");
    private final By btnQtyPlus       = By.cssSelector(".qty-btn.plus");
    private final By btnQtyMinus      = By.cssSelector(".qty-btn.minus");
    private final By chkSelectAll     = By.id("selectAllCheckbox");
    private final By btnBulkDelete    = By.id("bulkDeleteBtn");
    private final By btnItemDelete    = By.cssSelector(".cart-item-delete-btn");
    private final By modalDeleteConfirm = By.id("deleteConfirmModal");
    private final By btnConfirmDelete = By.id("confirmDeleteBtn");
    private final By btnCancelDelete  = By.cssSelector("button[data-close='deleteConfirmModal']");
    private final By radioDepositPayment = By.cssSelector("input[name='cart_payment_type'][value='deposit']");
    private final By btnIncreaseDeposit = By.cssSelector("button.deposit-stepper-btn[data-delta='5']");
    private final By btnDecreaseDeposit = By.cssSelector("button.deposit-stepper-btn[data-delta='-5']");
    private final By lblDepositPercent = By.id("depositPercentValue");
    private final By lblDepositAmount = By.id("depositAmountText");
    private final By checkoutMarker    = By.id("orderScreen");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang giỏ hàng trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "cart/");
    }

    /** Đợi giỏ hàng load xong. */
    public void waitForCartToLoad() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(driver -> !driver.findElements(rowCartItems).isEmpty()
                            || !driver.findElements(lblEmptyCart).isEmpty());
            
            // Đợi JavaScript load xong
            sleep(2000);
            
            // Verify JavaScript đã load
            Boolean jsReady = (Boolean) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return document.readyState === 'complete';");
            System.out.println("CartPage: JavaScript ready = " + jsReady);
        } catch (Exception ignored) {
        }
    }

    /** Tick checkbox "Chọn tất cả" để tổng tiền được cập nhật. */
    public void selectAllItems() {
        try {
            // Thử click vào label trước
            try {
                WebElement label = DriverManager.getDriver().findElement(By.cssSelector("label[for='selectAllCheckbox']"));
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].scrollIntoView({block: 'center'});", label);
                sleep(500);
                label.click();
                sleep(1000);
                System.out.println("CartPage: Da click label checkbox chon tat ca");
                return;
            } catch (Exception e1) {
                System.out.println("CartPage: Khong tim thay label, thu click checkbox truc tiep");
            }
            
            // Nếu không có label, click checkbox
            WebElement chk = DriverManager.getDriver().findElement(chkSelectAll);
            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("arguments[0].scrollIntoView({block: 'center'});", chk);
            sleep(500);
            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("arguments[0].click();", chk);
            sleep(1000);
            System.out.println("CartPage: Da click checkbox chon tat ca");
        } catch (Exception e) {
            System.out.println("CartPage: Loi khi chon checkbox: " + e.getMessage());
        }
    }

    /** Click checkbox của sản phẩm đầu tiên (ô tròn bên trái ảnh). */
    public void selectFirstItem() {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            if (!items.isEmpty()) {
                WebElement firstItem = items.get(0);
                
                // Tìm checkbox trong item đầu tiên
                List<WebElement> checkboxes = firstItem.findElements(By.cssSelector("input.item-checkbox"));
                if (!checkboxes.isEmpty()) {
                    WebElement checkbox = checkboxes.get(0);
                    String checkboxId = checkbox.getAttribute("id");
                    String itemId = firstItem.getAttribute("data-item-id");
                    
                    System.out.println("CartPage: Checkbox ID = " + checkboxId + ", Item ID = " + itemId);
                    
                    // Scroll to checkbox
                    ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                            .executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
                    sleep(1000);
                    
                    // Inject error tracking
                    ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                            .executeScript(
                                "window.lastAjaxError = null;" +
                                "window.lastAjaxSuccess = null;" +
                                "const originalFetch = window.fetch;" +
                                "window.fetch = function(...args) {" +
                                "  console.log('AJAX call:', args);" +
                                "  return originalFetch.apply(this, args)" +
                                "    .then(r => { window.lastAjaxSuccess = true; return r; })" +
                                "    .catch(e => { window.lastAjaxError = e.message; throw e; });" +
                                "};"
                            );
                    
                    // Click checkbox bằng Selenium click thông thường (giống user thật)
                    try {
                        checkbox.click();
                        System.out.println("CartPage: Da click checkbox bang Selenium click");
                    } catch (Exception e1) {
                        System.out.println("CartPage: Selenium click fail, dung JavaScript click");
                        ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                                .executeScript("arguments[0].click();", checkbox);
                    }
                    
                    System.out.println("CartPage: Dang doi AJAX...");
                    sleep(5000); // Đợi AJAX hoàn thành
                    
                    // Verify checkbox đã được chọn
                    boolean isChecked = (Boolean) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                            .executeScript("return arguments[0].checked;", checkbox);
                    System.out.println("CartPage: Checkbox checked = " + isChecked);
                    
                    // Check AJAX result
                    Object ajaxError = ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                            .executeScript("return window.lastAjaxError;");
                    Object ajaxSuccess = ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                            .executeScript("return window.lastAjaxSuccess;");
                    
                    System.out.println("CartPage: AJAX Error = " + ajaxError);
                    System.out.println("CartPage: AJAX Success = " + ajaxSuccess);
                }
            }
        } catch (Exception e) {
            System.out.println("CartPage: Loi khi chon checkbox san pham: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Click nút "Xóa mục đã chọn". */
    public void clickBulkDelete() {
        try {
            DriverManager.getDriver().findElement(btnBulkDelete).click();
            sleep(500);
        } catch (Exception ignored) {
        }
    }

    /** Click nút "Xóa" của sản phẩm đầu tiên. */
    public void clickDeleteFirstItem() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (!items.isEmpty()) {
            List<WebElement> deleteButtons = items.get(0).findElements(btnItemDelete);
            if (!deleteButtons.isEmpty()) {
                deleteButtons.get(0).click();
                sleep(500);
            }
        }
    }

    /** Click nút "Xác nhận xóa" trong modal. */
    public void confirmDelete() {
        try {
            DriverManager.getDriver().findElement(btnConfirmDelete).click();
            sleep(1000);
        } catch (Exception ignored) {
        }
    }

    /** Click nút "Hủy" trong modal xóa. */
    public void cancelDelete() {
        try {
            DriverManager.getDriver().findElement(btnCancelDelete).click();
            sleep(500);
        } catch (Exception ignored) {
        }
    }

    /** Kiểm tra modal xác nhận xóa có hiển thị không. */
    public boolean isDeleteModalVisible() {
        try {
            WebElement modal = DriverManager.getDriver().findElement(modalDeleteConfirm);
            return modal.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Chọn phương thức thanh toán cọc. */
    public void selectDepositPayment() {
        try {
            WebElement radio = DriverManager.getDriver().findElement(radioDepositPayment);
            
            // Scroll to radio button
            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("arguments[0].scrollIntoView({block: 'center'});", radio);
            sleep(500);
            
            // Click radio button
            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("arguments[0].click();", radio);
            sleep(1000);
            
            System.out.println("CartPage: Da chon phuong thuc thanh toan coc");
        } catch (Exception e) {
            System.out.println("CartPage: Loi khi chon thanh toan coc: " + e.getMessage());
        }
    }

    /** Click nút tăng tiền cọc (▲). */
    public void increaseDeposit() {
        try {
            DriverManager.getDriver().findElement(btnIncreaseDeposit).click();
            sleep(500);
        } catch (Exception ignored) {
        }
    }

    /** Click nút giảm tiền cọc (▼). */
    public void decreaseDeposit() {
        try {
            DriverManager.getDriver().findElement(btnDecreaseDeposit).click();
            sleep(500);
        } catch (Exception ignored) {
        }
    }

    /** Lấy % tiền cọc. */
    public String getDepositPercent() {
        try {
            return DriverManager.getDriver().findElement(lblDepositPercent).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lấy % tiền cọc dưới dạng số. */
    public int getDepositPercentAsInt() {
        String percent = getDepositPercent();
        try {
            return Integer.parseInt(percent.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    /** Lấy số tiền cọc. */
    public String getDepositAmount() {
        try {
            return DriverManager.getDriver().findElement(lblDepositAmount).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Giảm số lượng sản phẩm đầu tiên (nếu qty=1 thì xóa). */
    public void decreaseFirstItemQuantity() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (!items.isEmpty()) {
            clickWithinFirstItem(items, btnQtyMinus);
            sleep(500);
        }
    }

    /** Tăng số lượng sản phẩm đầu tiên. */
    public void increaseFirstItemQuantity() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (!items.isEmpty()) {
            clickWithinFirstItem(items, btnQtyPlus);
            sleep(500);
        }
    }

    /** Nhập số lượng hợp lệ cho sản phẩm đầu tiên. */
    public void setFirstItemQuantity(int quantity) {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (items.isEmpty()) {
            return;
        }

        WebElement firstItem = items.get(0);
        List<WebElement> qtyInputs = firstItem.findElements(qtyInput);
        if (!qtyInputs.isEmpty()) {
            WebElement input = qtyInputs.get(0);
            input.click();
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            input.sendKeys(String.valueOf(quantity));
            input.sendKeys(Keys.TAB);
        } else {
            int current = getFirstItemQuantityAsInt();
            while (current < quantity) {
                clickWithinFirstItem(items, btnQtyPlus);
                current++;
            }
            while (current > quantity) {
                clickWithinFirstItem(items, btnQtyMinus);
                current--;
            }
        }
        sleep(500);
    }

    /** Xóa toàn bộ sản phẩm khỏi giỏ hiện tại. */
    public void clearCart() {
        for (int i = 0; i < 10 && getCartItemCount() > 0; i++) {
            clickDeleteFirstItem();
            sleep(300);
            confirmDelete();
            sleep(500);
        }
    }

    /** Nhập mã giảm giá và áp dụng. */
    public void applyCoupon(String couponCode) {
        DriverManager.getDriver().findElement(txtCoupon).clear();
        DriverManager.getDriver().findElement(txtCoupon).sendKeys(couponCode);
        DriverManager.getDriver().findElement(btnApplyCoupon).click();
    }

    /** Click nút "TIẾN HÀNH THANH TOÁN" và mở màn hình checkout. */
    public CheckoutPage clickCheckout() {
        DriverManager.getDriver().findElement(btnCheckout).click();
        return new CheckoutPage();
    }

    /** Click nút "Mua sắm ngay" khi giỏ hàng trống. */
    public CatalogPage clickShopNow() {
        DriverManager.getDriver().findElement(btnShopNow).click();
        return new CatalogPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số sản phẩm trong giỏ. */
    public int getCartItemCount() {
        return DriverManager.getDriver().findElements(rowCartItems).size();
    }

    /** Lấy tổng tiền. */
    public String getTotalPrice() {
        try {
            return DriverManager.getDriver().findElement(lblTotalPrice).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiểm tra giỏ hàng có trống không. */
    public boolean isCartEmpty() {
        return !DriverManager.getDriver().findElements(lblEmptyCart).isEmpty();
    }

    /** Kiểm tra giỏ có sản phẩm không. */
    public boolean hasCartItems() {
        return getCartItemCount() > 0;
    }

    /** Lấy tên sản phẩm đầu tiên trong giỏ. */
    public String getFirstItemName() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (items.isEmpty()) {
            return "";
        }
        try {
            return items.get(0).findElement(By.cssSelector("h3")).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lấy số lượng sản phẩm đầu tiên dưới dạng text. */
    public String getFirstItemQuantity() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (items.isEmpty()) {
            return "";
        }

        try {
            WebElement input = items.get(0).findElement(qtyInput);
            String value = input.getAttribute("value");
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        } catch (Exception ignored) {
        }

        try {
            return items.get(0).findElement(qtyInput).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lấy số lượng sản phẩm đầu tiên dưới dạng số. */
    public int getFirstItemQuantityAsInt() {
        String quantity = getFirstItemQuantity();
        try {
            return Integer.parseInt(quantity.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    /** Kiểm tra nút checkout có bị disable không. */
    public boolean isCheckoutDisabled() {
        try {
            WebElement button = DriverManager.getDriver().findElement(btnCheckout);
            return !button.isEnabled() || "true".equalsIgnoreCase(button.getAttribute("disabled"))
                    || "true".equalsIgnoreCase(button.getAttribute("aria-disabled"));
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra đang ở trang cart không. */
    public boolean isOnCartPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/cart/");
    }

    /** Kiểm tra đã chuyển sang màn hình order (checkout step 2). */
    public boolean isOnOrderScreen() {
        return !DriverManager.getDriver().findElements(checkoutMarker).isEmpty();
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }


    /**
     * Kiểm tra giỏ hàng có sản phẩm với tên cho trước không.
     * So sánh không phân biệt hoa thường, trim whitespace.
     */
    public boolean hasItemByName(String name) {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        for (WebElement item : items) {
            try {
                String itemName = item.findElement(By.cssSelector("h3")).getText().trim();
                if (itemName.equalsIgnoreCase(name.trim())) return true;
            } catch (Exception ignored) {}
        }
        return false;
    }

    /**
     * Lấy số lượng của sản phẩm theo tên trong giỏ hàng.
     * Trả về 0 nếu không tìm thấy.
     */
    public int getItemQuantityByName(String name) {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        for (WebElement item : items) {
            try {
                String itemName = item.findElement(By.cssSelector("h3")).getText().trim();
                if (itemName.equalsIgnoreCase(name.trim())) {
                    List<WebElement> inputs = item.findElements(By.cssSelector(".qty-input"));
                    if (!inputs.isEmpty()) {
                        String val = inputs.get(0).getAttribute("value");
                        if (val == null || val.trim().isEmpty()) val = inputs.get(0).getText().trim();
                        return Integer.parseInt(val.replaceAll("[^0-9]", ""));
                    }
                }
            } catch (Exception ignored) {}
        }
        return 0;
    }

    /**
     * Kiểm tra sản phẩm theo tên có đang được checked (checkbox được chọn) không.
     * Trả về false nếu không tìm thấy sản phẩm.
     */
    public boolean isItemCheckedByName(String name) {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        for (WebElement item : items) {
            try {
                String itemName = item.findElement(By.cssSelector("h3")).getText().trim();
                if (itemName.equalsIgnoreCase(name.trim())) {
                    List<WebElement> checkboxes = item.findElements(By.cssSelector("input.item-checkbox"));
                    if (!checkboxes.isEmpty()) {
                        return checkboxes.get(0).isSelected();
                    }
                }
            } catch (Exception ignored) {}
        }
        return false;
    }

    // ----------------------------------------------------------------
    // Internal helpers
    // ----------------------------------------------------------------

    private void clickWithinFirstItem(List<WebElement> items, By locator) {
        if (!items.isEmpty()) {
            List<WebElement> buttons = items.get(0).findElements(locator);
            if (!buttons.isEmpty()) {
                buttons.get(0).click();
            }
        }
    }

    private void clickIfPresent(By locator) {
        List<WebElement> elements = DriverManager.getDriver().findElements(locator);
        if (!elements.isEmpty()) {
            elements.get(0).click();
        }
    }
}
