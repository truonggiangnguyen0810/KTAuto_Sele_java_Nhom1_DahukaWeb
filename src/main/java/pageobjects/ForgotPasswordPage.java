package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * ForgotPasswordPage — trang đổi mật khẩu công khai (/account/public-change-password/).
 *
 * Locators từ registration/password_reset_confirm.html:
 *   - #id_phone              → Số điện thoại
 *   - #id_current_password   → Mật khẩu hiện tại
 *   - #id_new_password       → Mật khẩu mới
 *   - #id_confirm_password   → Xác nhận mật khẩu mới
 *   - button[type='submit'].btn-minimal → nút "Cập nhật mật khẩu"
 *   - .login-message.error   → thông báo lỗi non-field
 *
 * Mapping manual test cases:
 *   AUTH015 — Đổi mật khẩu thành công (SĐT + mật khẩu cũ đúng)
 *   AUTH016 — SĐT không tồn tại trong hệ thống
 *   AUTH017 — Bỏ trống / sai định dạng SĐT
 *   AUTH020 — Đặt lại mật khẩu thành công → redirect về login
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
    // Lỗi non-field từ form validation (mật khẩu không khớp, quá ngắn...)
    private final By lblFormError       = By.cssSelector(".login-message.error");
    // Lỗi từ Django messages.error() — hiển thị qua toast (SĐT/mật khẩu sai)
    private final By lblToast           = By.cssSelector(".site-toast.show span");
    private final By lnkBackToLogin     = By.cssSelector("a[href*='login']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trực tiếp trang đổi mật khẩu. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "account/public-change-password/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /**
     * Điền đầy đủ form và submit.
     *
     * @param phone           Số điện thoại đã đăng ký
     * @param currentPassword Mật khẩu hiện tại
     * @param newPassword     Mật khẩu mới
     * @param confirmPassword Xác nhận mật khẩu mới
     */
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

    /**
     * Chỉ điền SĐT rồi submit (để test validation bỏ trống các field còn lại).
     */
    public void submitPhoneOnly(String phone) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    /**
     * Submit form hoàn toàn trống.
     */
    public void submitEmpty() {
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    /** Click link "Quay lại Đăng nhập". */
    public LoginPage gotoLoginPage() {
        DriverManager.getDriver().findElement(lnkBackToLogin).click();
        return new LoginPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /**
     * Lấy thông báo lỗi — kiểm tra cả 2 nguồn:
     *   1. Form validation error (.login-message.error) — mật khẩu không khớp, quá ngắn
     *   2. Django messages toast (.site-toast.show span) — SĐT/mật khẩu cũ sai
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

    /**
     * Kiểm tra đang ở trang đổi mật khẩu không (dựa vào URL).
     */
    public boolean isOnForgotPasswordPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("public-change-password");
    }

    /**
     * Kiểm tra đã redirect về trang login chưa.
     */
    public boolean isOnLoginPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/accounts/login/");
    }

    /** Lấy URL hiện tại. */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    /**
     * Lấy validation message của trình duyệt trên field SĐT
     * (HTML5 required / pattern validation).
     */
    public String getPhoneValidationMessage() {
        try {
            return (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;",
                            DriverManager.getDriver().findElement(txtPhone));
        } catch (Exception e) {
            return "";
        }
    }
}
