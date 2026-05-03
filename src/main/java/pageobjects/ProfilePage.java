package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * ProfilePage — trang thông tin cá nhân.
 *
 * URL: /account/profile/
 * Template: profile.html
 * Form: CustomerForm (core/forms.py)
 *
 * Locators:
 *   - #id_last_name   → Họ (Django form field)
 *   - #id_first_name  → Tên (Django form field)
 *   - #id_phone       → Số điện thoại
 *   - #id_email       → Email
 *   - #id_birthday    → Ngày sinh (hidden input — giá trị được set qua JS từ 3 select)
 *   - #bday_day, #bday_month, #bday_year → 3 select ngày sinh
 *   - input[name='gender'] → radio Giới tính (id: gender_male/female/other)
 *   - button.account-btn-outline[type='submit'] → nút "Lưu thay đổi"
 *   - .account-errors / .errorlist → thông báo lỗi
 *   - a[href*='change_password'] → link đổi mật khẩu
 *   - .account-sidebar a → sidebar navigation
 */
public class ProfilePage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By txtLastName  = By.id("id_last_name");
    private final By txtFirstName = By.id("id_first_name");
    private final By txtPhone     = By.id("id_phone");
    private final By txtEmail     = By.id("id_email");
    private final By hidBirthday  = By.id("id_birthday");
    private final By selBdayDay   = By.id("bday_day");
    private final By selBdayMonth = By.id("bday_month");
    private final By selBdayYear  = By.id("bday_year");
    private final By rdoGender    = By.cssSelector("input[name='gender']");
    private final By btnSave      = By.cssSelector("button.account-btn-outline[type='submit']");
    private final By lblErrors    = By.cssSelector(".account-errors, .errorlist");
    private final By lnkChangePwd = By.cssSelector("a[href*='change-password']");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/profile/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Cập nhật họ và tên rồi lưu. */
    public void updateName(String lastName, String firstName) {
        DriverManager.getDriver().findElement(txtLastName).clear();
        DriverManager.getDriver().findElement(txtLastName).sendKeys(lastName);
        DriverManager.getDriver().findElement(txtFirstName).clear();
        DriverManager.getDriver().findElement(txtFirstName).sendKeys(firstName);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Cập nhật email rồi lưu. */
    public void updateEmail(String email) {
        DriverManager.getDriver().findElement(txtEmail).clear();
        DriverManager.getDriver().findElement(txtEmail).sendKeys(email);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Cập nhật số điện thoại rồi lưu. */
    public void updatePhone(String phone) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /**
     * Cập nhật ngày sinh rồi lưu.
     * Template dùng 3 select (bday_day, bday_month, bday_year) + hidden input #id_birthday.
     * Cần chọn từng select và set hidden input qua JS.
     *
     * @param date định dạng "yyyy-MM-dd", ví dụ "1995-01-01"
     */
    public void updateBirthday(String date) {
        try {
            String[] parts = date.split("-");
            if (parts.length != 3) return;
            int year  = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            int day   = Integer.parseInt(parts[2]);

            // Chọn ngày
            org.openqa.selenium.support.ui.Select selDay =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selBdayDay));
            selDay.selectByValue(String.valueOf(day));

            // Chọn tháng
            org.openqa.selenium.support.ui.Select selMonth =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selBdayMonth));
            selMonth.selectByValue(String.valueOf(month));

            // Chọn năm
            org.openqa.selenium.support.ui.Select selYear =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selBdayYear));
            selYear.selectByValue(String.valueOf(year));

            // Set hidden input qua JS (template dùng hidden input để submit)
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript(
                    "document.getElementById('id_birthday').value = arguments[0];", date);

        } catch (Exception e) {
            // Fallback: thử sendKeys trực tiếp vào hidden input qua JS
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript(
                    "document.getElementById('id_birthday').value = arguments[0];", date);
        }
        DriverManager.getDriver().findElement(btnSave).click();
    }

    /** Chọn giới tính theo value ("male" / "female" / "other"). */
    public void selectGender(String value) {
        List<WebElement> radios = DriverManager.getDriver().findElements(rdoGender);
        for (WebElement radio : radios) {
            if (value.equals(radio.getAttribute("value"))) {
                radio.click();
                return;
            }
        }
    }

    /** Click nút "Lưu thay đổi". */
    public void clickSave() {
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

    public String getEmail() {
        return DriverManager.getDriver().findElement(txtEmail).getAttribute("value");
    }

    /** Lấy giá trị ngày sinh từ hidden input (định dạng yyyy-MM-dd). */
    public String getBirthday() {
        return DriverManager.getDriver().findElement(hidBirthday).getAttribute("value");
    }

    /** Lấy value của radio giới tính đang được chọn. */
    public String getSelectedGender() {
        List<WebElement> radios = DriverManager.getDriver().findElements(rdoGender);
        for (WebElement radio : radios) {
            if (radio.isSelected()) return radio.getAttribute("value");
        }
        return "";
    }

    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            return DriverManager.getDriver().findElement(lblErrors).getText().trim();
        } catch (Exception e) { return ""; }
    }

    public boolean isOnProfilePage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/profile/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
