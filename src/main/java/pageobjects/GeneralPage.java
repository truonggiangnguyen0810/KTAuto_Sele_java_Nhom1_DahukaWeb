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
    private final By lnkOrders        = By.cssSelector(".site-user-menu a[href*='order']");
    private final By formLogout       = By.id("logout-form");
    private final By lnkLogin         = By.cssSelector(".site-user-menu a[href*='login']");
    private final By lnkRegister      = By.cssSelector("a[href*='signup']");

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
