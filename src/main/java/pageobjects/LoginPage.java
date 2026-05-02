package pageobjects;

import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage — trang đăng nhập (/accounts/login/).
 *
 * HTML locators từ registration/login.html:
 *   - #id_username  → input số điện thoại
 *   - #id_password  → input mật khẩu
 *   - button[type='submit'].btn-minimal → nút Đăng nhập
 *   - .login-message.error → thông báo lỗi non-field (sai tài khoản/mật khẩu)
 *   - .login-message.success → thông báo success (django messages)
 */
public class LoginPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtPhone           = By.id("id_username");
    private final By txtPassword        = By.id("id_password");
    private final By btnLogin           = By.cssSelector("button[type='submit'].btn-minimal");
    private final By lblError           = By.cssSelector(".login-message.error");
    private final By lblMessage         = By.cssSelector(".login-message");
    private final By lnkRegister        = By.cssSelector("a[href*='signup']");
    private final By lnkForgotPassword  = By.cssSelector("a[href*='public-change-password']");

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /**
     * Nhập số điện thoại + mật khẩu rồi click Đăng nhập.
     */
    public void login(String phone, String password) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(txtPassword).clear();
        DriverManager.getDriver().findElement(txtPassword).sendKeys(password);
        DriverManager.getDriver().findElement(btnLogin).click();
    }

    /**
     * Click link "Đăng ký" trên trang login.
     */
    public RegisterPage gotoRegisterPage() {
        DriverManager.getDriver().findElement(lnkRegister).click();
        return new RegisterPage();
    }

    /**
     * Click link "Đổi mật khẩu?" trên trang login → vào trang ForgotPassword.
     */
    public ForgotPasswordPage gotoForgotPasswordPage() {
        DriverManager.getDriver().findElement(lnkForgotPassword).click();
        return new ForgotPasswordPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /**
     * Lấy thông báo lỗi đăng nhập (sai tài khoản / mật khẩu).
     * Chờ tối đa 5 giây để element xuất hiện.
     */
    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblError));
            return DriverManager.getDriver().findElement(lblError).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Lấy bất kỳ thông báo nào trên trang login (error hoặc success).
     */
    public String getMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblMessage));
            return DriverManager.getDriver().findElement(lblMessage).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Kiểm tra đang ở trang login không (dựa vào URL).
     */
    public boolean isOnLoginPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/accounts/login/");
    }

    /**
     * Lấy URL hiện tại.
     */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
