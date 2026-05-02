package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * ForgotPasswordPage — trang đổi mật khẩu công khai (không cần đăng nhập).
 *
 * URL: /account/public-change-password/
 * Template: registration/password_reset_confirm.html
 * Form: PublicPasswordChangeForm (account/forms.py)
 *
 * Form fields (từ PublicPasswordChangeForm):
 *   - phone            → id_phone
 *   - current_password → id_current_password
 *   - new_password     → id_new_password
 *   - confirm_password → id_confirm_password
 *
 * Locators:
 *   - #id_phone              → Số điện thoại
 *   - #id_current_password   → Mật khẩu hiện tại
 *   - #id_new_password       → Mật khẩu mới
 *   - #id_confirm_password   → Xác nhận mật khẩu mới
 *   - button[type='submit'].btn-minimal → nút submit
 *   - .login-message.error   → lỗi form validation
 *   - Django messages → hiển thị qua site toast hoặc messages framework
 */
public class ForgotPasswordPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtPhone           = By.id("id_phone");
    private final By txtCurrentPassword = By.id("id_current_password");
    private final By txtNewPassword     = By.id("id_new_password");
    private final By txtConfirmPassword = By.id("id_confirm_password");
    private final By btnSubmit          = By.cssSelector("button[type='submit'].btn-minimal");
    private final By lblFormError       = By.cssSelector(".login-message.error, .errorlist, ul.messages li.error");
    private final By lblToast           = By.cssSelector(".site-toast span, #siteToastWrap span");
    private final By lnkBackToLogin     = By.cssSelector("a[href*='login']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trực tiếp trang đổi mật khẩu công khai. */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/public-change-password/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Điền đầy đủ form và submit. */
    public void submitForm(String phone, String currentPassword,
                           String newPassword, String confirmPassword) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(txtCurrentPassword).clear();
        DriverManager.getDriver().findElement(txtCurrentPassword).sendKeys(currentPassword);
        DriverManager.getDriver().findElement(txtNewPassword).clear();
        DriverManager.getDriver().findElement(txtNewPassword).sendKeys(newPassword);
        DriverManager.getDriver().findElement(txtConfirmPassword).clear();
        DriverManager.getDriver().findElement(txtConfirmPassword).sendKeys(confirmPassword);
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    /** Submit form hoàn toàn trống (test browser validation). */
    public void submitEmpty() {
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    /** Click link quay lại trang đăng nhập. */
    public LoginPage gotoLoginPage() {
        DriverManager.getDriver().findElement(lnkBackToLogin).click();
        return new LoginPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /**
     * Lấy thông báo lỗi — kiểm tra cả form error và Django messages toast.
     * Chờ tối đa 5 giây.
     */
    public String getErrorMessage() {
        // Thử form error trước
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblFormError));
            String msg = DriverManager.getDriver().findElement(lblFormError).getText().trim();
            if (!msg.isEmpty()) return msg;
        } catch (Exception ignored) {}

        // Thử Django messages toast
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblToast));
            return DriverManager.getDriver().findElement(lblToast).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lấy validation message HTML5 của field phone. */
    public String getPhoneValidationMessage() {
        try {
            return (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;",
                            DriverManager.getDriver().findElement(txtPhone));
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnForgotPasswordPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("public-change-password");
    }

    public boolean isOnLoginPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/accounts/login/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
