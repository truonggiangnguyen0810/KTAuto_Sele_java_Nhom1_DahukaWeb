package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * ChangePasswordPage — trang đổi mật khẩu (đã đăng nhập).
 *
 * URL: /account/change-password/
 * Template: registration/password_change_form.html
 * Form: PasswordChangeForm (core/forms.py)
 *
 * Locators:
 *   - #id_old_password     → Mật khẩu cũ
 *   - #id_new_password     → Mật khẩu mới
 *   - #id_confirm_password → Xác nhận mật khẩu
 *   - button.account-btn-dark[type='submit'] → nút "Lưu"
 *   - .errorlist           → thông báo lỗi từng field
 *   - .errorlist (non_field_errors) → lỗi chung (mật khẩu không khớp)
 *   - a[href*='profile_view'] → link "×" quay về profile
 */
public class ChangePasswordPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtOldPassword     = By.id("id_old_password");
    private final By txtNewPassword     = By.id("id_new_password");
    private final By txtConfirmPassword = By.id("id_confirm_password");
    private final By btnSave            = By.cssSelector("button.account-btn-dark[type='submit']");
    private final By lblErrors          = By.cssSelector(".errorlist");
    private final By lnkClose           = By.cssSelector("a[href*='profile']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang đổi mật khẩu trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/change-password/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Điền form và submit. */
    public void changePassword(String oldPassword, String newPassword, String confirmPassword) {
        DriverManager.getDriver().findElement(txtOldPassword).clear();
        DriverManager.getDriver().findElement(txtOldPassword).sendKeys(oldPassword);
        DriverManager.getDriver().findElement(txtNewPassword).clear();
        DriverManager.getDriver().findElement(txtNewPassword).sendKeys(newPassword);
        DriverManager.getDriver().findElement(txtConfirmPassword).clear();
        DriverManager.getDriver().findElement(txtConfirmPassword).sendKeys(confirmPassword);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Click nút "×" để quay về profile. */
    public ProfilePage clickClose() {
        DriverManager.getDriver().findElement(lnkClose).click();
        return new ProfilePage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            return DriverManager.getDriver().findElement(lblErrors).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnChangePasswordPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/change-password/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
