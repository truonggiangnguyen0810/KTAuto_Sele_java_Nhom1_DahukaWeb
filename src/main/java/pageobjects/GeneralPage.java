package pageobjects;

import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * GeneralPage — header/nav dùng chung trên toàn bộ website DAHUKA.
 */
public class GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Header / Nav
    // ----------------------------------------------------------------
    private final By lnkCart          = By.cssSelector("a[href*='/cart/']");
    private final By btnUserToggle    = By.id("siteUserToggle");
    private final By lnkProfile       = By.cssSelector("a[href*='profile']");
    private final By lnkAddressBook   = By.cssSelector("a[href*='address']");
    private final By lnkOrders        = By.cssSelector(".site-user-menu a[href*='purchases']");
    private final By formLogout       = By.id("logout-form");
    private final By lnkLogin         = By.cssSelector(".site-user-menu a[href*='login']");
    private final By lnkRegister      = By.cssSelector("a[href*='signup']");

    // Search — thanh tìm kiếm header
    private final By btnSearchToggle   = By.id("headerSearchToggle");
    private final By searchWrapper     = By.id("headerSearchWrapper");
    private final By searchInput       = By.id("headerSearchInput");

    // Centered popup — popup giữa màn hình (feature-popup, promo-modal, v.v.)
    private final By featurePopup      = By.cssSelector(".feature-popup.is-open");
    private final By promoModal        = By.cssSelector(".promo-modal.active");

    // Toast / thông báo toàn trang
    private final By lblToast         = By.cssSelector(".site-toast span");
    private final By wrapToast        = By.id("siteToastWrap");

    // ----------------------------------------------------------------
    // Navigation helpers
    // ----------------------------------------------------------------

    /** Mở dropdown user menu. */
    public void openUserMenu() {
        DriverManager.getDriver().findElement(btnUserToggle).click();
    }

    public LoginPage gotoLoginPage() {
        openUserMenu();
        DriverManager.getDriver().findElement(lnkLogin).click();
        return new LoginPage();
    }

    public RegisterPage gotoRegisterPage() {
        DriverManager.getDriver().findElement(lnkRegister).click();
        return new RegisterPage();
    }

    public CartPage gotoCartPage() {
        DriverManager.getDriver().findElement(lnkCart).click();
        return new CartPage();
    }

    public ProfilePage gotoProfilePage() {
        openUserMenu();
        DriverManager.getDriver().findElement(lnkProfile).click();
        return new ProfilePage();
    }

    public AddressPage gotoAddressPage() {
        openUserMenu();
        DriverManager.getDriver().findElement(lnkAddressBook).click();
        return new AddressPage();
    }

    public OrderPage gotoOrderPage() {
        openUserMenu();
        DriverManager.getDriver().findElement(lnkOrders).click();
        return new OrderPage();
    }

    /** Đăng xuất bằng cách submit form logout (dùng JS như website). */
    public void logout() {
        openUserMenu();
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("document.getElementById('logout-form').submit();");
    }

    // ----------------------------------------------------------------
    // Search Actions — Tìm kiếm header
    // ----------------------------------------------------------------

    /** Click nut tim kiem (icon kinh lup) tren header. */
    public void clickSearchToggle() {
        DriverManager.getDriver().findElement(btnSearchToggle).click();
        sleep(500);
    }

    // ----------------------------------------------------------------
    // Centered Popup Checks — Kiểm tra popup giữa màn hình
    // ----------------------------------------------------------------

    /**
     * Kiem tra co popup nao hien thi giua man hinh khong.
     * Bao gom: feature-popup (class "is-open"), promo-modal (class "active").
     * @return true neu co bat ky popup nao dang hien giua man hinh.
     */
    public boolean isCenteredPopupVisible() {
        WebDriver driver = DriverManager.getDriver();
        boolean featureVisible = !driver.findElements(featurePopup).isEmpty();
        boolean promoVisible = !driver.findElements(promoModal).isEmpty();
        return featureVisible || promoVisible;
    }

    /**
     * Cho popup giua man hinh xuat hien trong toi da maxWaitSeconds.
     * @return true neu tim thay popup trong thoi gian cho, false neu het thoi gian.
     */
    public boolean waitForCenteredPopup(int maxWaitSeconds) {
        WebDriver driver = DriverManager.getDriver();
        long deadline = System.currentTimeMillis() + maxWaitSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            boolean featureVisible = !driver.findElements(featurePopup).isEmpty();
            boolean promoVisible = !driver.findElements(promoModal).isEmpty();
            if (featureVisible || promoVisible) return true;
            sleep(300);
        }
        return false;
    }

    /**
     * Lay text cua popup giua man hinh dang hien thi (neu co).
     * Kiem tra tung loai popup va tra ve noi dung tuong ung.
     */
    public String getCenteredPopupInfo() {
        WebDriver driver = DriverManager.getDriver();
        if (!driver.findElements(featurePopup).isEmpty()) {
            return "feature-popup is-open";
        }
        if (!driver.findElements(promoModal).isEmpty()) {
            return "promo-modal active";
        }
        return "none";
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Lấy text toast thông báo đầu tiên (success hoặc error). */
    public String getToastMessage() {
        WebDriver driver = DriverManager.getDriver();
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(wrapToast));
            return driver.findElement(lblToast).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiểm tra user đã đăng nhập chưa (dựa vào sự tồn tại của link cart). */
    public boolean isLoggedIn() {
        List<WebElement> cartLinks = DriverManager.getDriver().findElements(lnkCart);
        return !cartLinks.isEmpty();
    }

    // ----------------------------------------------------------------
    // Utility
    // ----------------------------------------------------------------
    protected void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
