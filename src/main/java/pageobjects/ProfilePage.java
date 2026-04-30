package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * ProfilePage — trang thông tin cá nhân (/account/profile/).
 *
 * Locators từ profile.html (extends account_base.html):
 *   - #id_last_name → Họ
 *   - #id_first_name → Tên
 *   - #id_phone → Số điện thoại
 *   - #id_email → Email
 *   - button.account-btn-outline[type='submit'] → nút "Lưu thay đổi"
 *   - .account-errors / .errorlist → thông báo lỗi
 *   - a[href*='change_password'] → link đổi mật khẩu
 */
public class ProfilePage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtLastName    = By.id("id_last_name");
    private final By txtFirstName   = By.id("id_first_name");
    private final By txtPhone       = By.id("id_phone");
    private final By txtEmail       = By.id("id_email");
    private final By btnSave        = By.cssSelector("button.account-btn-outline[type='submit']");
    private final By lblErrors      = By.cssSelector(".account-errors, .errorlist");
    private final By lnkChangePwd   = By.cssSelector("a[href*='change_password']");
    private final By lblHeading     = By.cssSelector(".account-heading");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang profile trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/account/profile/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Cập nhật họ và tên. */
    public void updateName(String lastName, String firstName) {
        DriverManager.getDriver().findElement(txtLastName).clear();
        DriverManager.getDriver().findElement(txtLastName).sendKeys(lastName);
        DriverManager.getDriver().findElement(txtFirstName).clear();
        DriverManager.getDriver().findElement(txtFirstName).sendKeys(firstName);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Cập nhật số điện thoại. */
    public void updatePhone(String phone) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Click link "Cập nhật" mật khẩu. */
    public ChangePasswordPage gotoChangePassword() {
        DriverManager.getDriver().findElement(lnkChangePwd).click();
        return new ChangePasswordPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public String getLastName() {
        return DriverManager.getDriver().findElement(txtLastName).getAttribute("value");
    }

    public String getFirstName() {
        return DriverManager.getDriver().findElement(txtFirstName).getAttribute("value");
    }

    public String getPhone() {
        return DriverManager.getDriver().findElement(txtPhone).getAttribute("value");
    }

    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            return DriverManager.getDriver().findElement(lblErrors).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnProfilePage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/profile/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
