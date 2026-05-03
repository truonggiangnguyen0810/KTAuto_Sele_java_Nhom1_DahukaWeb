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
        // 1. Thử .errorlist (lỗi form validation: không khớp, trống...)
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            String msg = DriverManager.getDriver().findElement(lblErrors).getText().trim();
            if (!msg.isEmpty()) return msg;
        } catch (Exception ignored) {}

        // 2. Đọc toast ngay từ DOM bằng JS — không wait, không throw exception
        // Toast "Mật khẩu cũ không chính xác" render ngay sau page load
        // nhưng tự ẩn sau vài giây — cần đọc trước khi nó ẩn
        try {
            String js =
                "var selectors = ['#siteToastWrap span','#siteToastWrap .toast-msg'," +
                "'.site-toast span','.site-toast .toast-msg'," +
                "'[id*=\"toast\"] span','[class*=\"toast\"] span'," +
                "'[class*=\"alert\"] span','[class*=\"message\"] span'];" +
                "for(var s=0;s<selectors.length;s++){" +
                "  var els=document.querySelectorAll(selectors[s]);" +
                "  for(var i=0;i<els.length;i++){" +
                "    var t=els[i].textContent.trim();" +
                "    if(t && t.length>3) return t;" +
                "  }" +
                "}" +
                // Fallback: tìm trong toàn bộ #siteToastWrap
                "var wrap=document.getElementById('siteToastWrap');" +
                "if(wrap){var t=wrap.textContent.trim();if(t && t.length>3) return t;}" +
                "return '';";
            String msg = (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript(js);
            if (msg != null && !msg.trim().isEmpty()) return msg.trim();
        } catch (Exception ignored) {}

        return "";
    }

    public boolean isOnChangePasswordPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/change-password/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
