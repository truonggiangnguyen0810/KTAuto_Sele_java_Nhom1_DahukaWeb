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
    private final By btnCheckout      = By.cssSelector("#cartCheckoutForm button[type='submit']");
    private final By txtCoupon        = By.id("couponCodeInput");
    private final By btnApplyCoupon   = By.cssSelector("#couponForm button[type='submit']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang giỏ hàng trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "cart/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Giảm số lượng sản phẩm đầu tiên (nếu qty=1 thì xóa). */
    public void decreaseFirstItemQuantity() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (!items.isEmpty()) {
            items.get(0).findElement(By.cssSelector(".qty-btn.minus")).click();
            sleep(500);
        }
    }

    /** Tăng số lượng sản phẩm đầu tiên. */
    public void increaseFirstItemQuantity() {
        List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
        if (!items.isEmpty()) {
            items.get(0).findElement(By.cssSelector(".qty-btn.plus")).click();
            sleep(500);
        }
    }

    /** Nhập mã giảm giá và áp dụng. */
    public void applyCoupon(String couponCode) {
        DriverManager.getDriver().findElement(txtCoupon).clear();
        DriverManager.getDriver().findElement(txtCoupon).sendKeys(couponCode);
        DriverManager.getDriver().findElement(btnApplyCoupon).click();
    }

    /** Click nút "TIẾN HÀNH THANH TOÁN". */
    public void clickCheckout() {
        DriverManager.getDriver().findElement(btnCheckout).click();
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

    /** Kiểm tra đang ở trang cart không. */
    public boolean isOnCartPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/cart/");
    }

    /** Kiểm tra đã chuyển sang màn hình order (checkout step 2). */
    public boolean isOnOrderScreen() {
        return !DriverManager.getDriver().findElements(By.id("orderScreen")).isEmpty();
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    /** Lay ten SP dau tien trong gio hang. */
    public String getFirstItemName() {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            if (!items.isEmpty()) {
                return items.get(0).findElement(By.cssSelector("h3")).getText().trim();
            }
        } catch (Exception e) {
        }
        return "";
    }

    /** Lay so luong (qty-input) cua SP dau tien trong gio hang. */
    public int getFirstItemQuantity() {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            if (!items.isEmpty()) {
                String val = items.get(0).findElement(By.cssSelector(".qty-input")).getAttribute("value");
                return Integer.parseInt(val.trim());
            }
        } catch (Exception e) {
        }
        return 0;
    }

    /** Lay URL chi tiet SP cua SP dau tien trong gio hang (link trong item-info > a). */
    public String getFirstItemProductUrl() {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            if (!items.isEmpty()) {
                return items.get(0).findElement(By.cssSelector(".item-info a")).getAttribute("href");
            }
        } catch (Exception e) {
        }
        return "";
    }

    /** Tim so luong SP trong gio hang theo ten (khong theo vi tri). Tra ve 0 neu khong tim thay. */
    public int getItemQuantityByName(String productName) {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            for (WebElement item : items) {
                String name = item.findElement(By.cssSelector("h3")).getText().trim();
                if (name.equalsIgnoreCase(productName.trim())) {
                    String val = item.findElement(By.cssSelector(".qty-input")).getAttribute("value");
                    return Integer.parseInt(val.trim());
                }
            }
        } catch (Exception e) {
        }
        return 0;
    }

    /** Kiem tra gio hang co chua SP theo ten hay khong. */
    public boolean hasItemByName(String productName) {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            for (WebElement item : items) {
                String name = item.findElement(By.cssSelector("h3")).getText().trim();
                if (name.equalsIgnoreCase(productName.trim())) {
                    return true;
                }
            }
        } catch (Exception e) {
        }
        return false;
    }

    /** Kiem tra SP theo ten co duoc checked (selected) hay khong. */
    public boolean isItemCheckedByName(String productName) {
        try {
            List<WebElement> items = DriverManager.getDriver().findElements(rowCartItems);
            for (WebElement item : items) {
                String name = item.findElement(By.cssSelector("h3")).getText().trim();
                if (name.equalsIgnoreCase(productName.trim())) {
                    return item.findElement(By.cssSelector(".item-checkbox")).isSelected();
                }
            }
        } catch (Exception e) {
        }
        return false;
    }
}
