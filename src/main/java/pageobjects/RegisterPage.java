package pageobjects;

import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * RegisterPage — trang đăng ký (/accounts/signup/).
 *
 * Locators từ registration/signup.html:
 *   - #id_last_name        → Họ
 *   - #id_first_name       → Tên
 *   - #id_phone            → Số điện thoại
 *   - #id_email            → Email (không bắt buộc)
 *   - #id_password         → Mật khẩu
 *   - #id_confirm_password → Xác nhận mật khẩu
 *   - button[type='submit'].btn-minimal → nút Đăng ký
 *   - .login-message.error → thông báo lỗi
 */
public class RegisterPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtLastName        = By.id("id_last_name");
    private final By txtFirstName       = By.id("id_first_name");
    private final By txtPhone           = By.id("id_phone");
    private final By txtEmail           = By.id("id_email");
    private final By txtPassword        = By.id("id_password");
    private final By txtConfirmPassword = By.id("id_confirm_password");
    private final By btnRegister        = By.cssSelector("button[type='submit'].btn-minimal");
    private final By lblError           = By.cssSelector(".login-message.error");
    private final By lnkLogin           = By.cssSelector("a[href*='login']");

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /**
     * Điền đầy đủ form đăng ký và submit.
     */
    public void register(String lastName, String firstName, String phone,
                         String password, String confirmPassword) {
        DriverManager.getDriver().findElement(txtLastName).clear();
        DriverManager.getDriver().findElement(txtLastName).sendKeys(lastName);
        DriverManager.getDriver().findElement(txtFirstName).clear();
        DriverManager.getDriver().findElement(txtFirstName).sendKeys(firstName);
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(txtPassword).clear();
        DriverManager.getDriver().findElement(txtPassword).sendKeys(password);
        DriverManager.getDriver().findElement(txtConfirmPassword).clear();
        DriverManager.getDriver().findElement(txtConfirmPassword).sendKeys(confirmPassword);
        DriverManager.getDriver().findElement(btnRegister).click();
    }

    /**
     * Điền form với email (tùy chọn).
     */
    public void registerWithEmail(String lastName, String firstName, String phone,
                                  String email, String password, String confirmPassword) {
        DriverManager.getDriver().findElement(txtLastName).clear();
        DriverManager.getDriver().findElement(txtLastName).sendKeys(lastName);
        DriverManager.getDriver().findElement(txtFirstName).clear();
        DriverManager.getDriver().findElement(txtFirstName).sendKeys(firstName);
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(txtEmail).clear();
        DriverManager.getDriver().findElement(txtEmail).sendKeys(email);
        DriverManager.getDriver().findElement(txtPassword).clear();
        DriverManager.getDriver().findElement(txtPassword).sendKeys(password);
        DriverManager.getDriver().findElement(txtConfirmPassword).clear();
        DriverManager.getDriver().findElement(txtConfirmPassword).sendKeys(confirmPassword);
        DriverManager.getDriver().findElement(btnRegister).click();
    }

    /**
     * Click link "Đăng nhập" trên trang register.
     */
    public LoginPage gotoLoginPage() {
        DriverManager.getDriver().findElement(lnkLogin).click();
        return new LoginPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /**
     * Lấy thông báo lỗi đầu tiên trên trang đăng ký.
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
     * Kiểm tra đang ở trang đăng ký không.
     * URL thực tế: /account/signup/ (không có 's')
     */
    public boolean isOnRegisterPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/signup/");
    }

    /**
     * Lấy URL hiện tại.
     */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
