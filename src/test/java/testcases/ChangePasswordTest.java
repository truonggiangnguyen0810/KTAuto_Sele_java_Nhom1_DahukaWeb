package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.ChangePasswordPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;

/**
 * ChangePasswordTest — theo TỔNG HỢP TEST CASE.xlsx (Sheet: TestAuto)
 *
 * CPW-001: Đổi mật khẩu thành công
 * CPW-002: Sau khi đổi mật khẩu, đăng nhập bằng mật khẩu mới
 * CPW-003: Sau khi đổi mật khẩu, mật khẩu cũ không còn hợp lệ
 * CPW-004: Nhập sai mật khẩu cũ
 * CPW-005: Mật khẩu mới và xác nhận không khớp
 * CPW-006: Để trống mật khẩu cũ
 * CPW-007: Để trống mật khẩu mới
 * CPW-008: Để trống xác nhận mật khẩu
 * CPW-009: Để trống tất cả 3 trường
 * CPW-010: Mật khẩu mới trùng với mật khẩu cũ
 * CPW-011: Mật khẩu mới ít hơn 6 ký tự
 * CPW-017: Session vẫn còn hiệu lực sau khi đổi mật khẩu thành công
 *
 * LƯU Ý:
 *   CPW-001/002/003/017 thực sự đổi mật khẩu. CPW-003 và CPW-017 tự đổi lại
 *   về Constant.PASSWORD sau khi test xong để không ảnh hưởng các TC khác.
 *   Các TC CPW-004~011 độc lập, không đổi mật khẩu thật.
 */
public class ChangePasswordTest extends BaseTest {

    private static final String TEMP_PASSWORD = "NewPass@2026";

    /** Helper: đăng nhập tài khoản chính và mở trang đổi mật khẩu. */
    private ChangePasswordPage loginAndOpenChangePwd() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);
        ChangePasswordPage changePwdPage = new ChangePasswordPage();
        changePwdPage.open();
        return changePwdPage;
    }

    /** Helper: đăng nhập bằng mật khẩu tùy chỉnh và mở trang đổi mật khẩu. */
    private ChangePasswordPage loginWithPasswordAndOpenChangePwd(String password) {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, password);
        sleep(1000);
        ChangePasswordPage changePwdPage = new ChangePasswordPage();
        changePwdPage.open();
        return changePwdPage;
    }

    // ----------------------------------------------------------------
    // CPW-001: Đổi mật khẩu thành công
    // ----------------------------------------------------------------
    @Test(priority = 1)
    public void CPW001_ChangePasswordSuccess() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
        sleep(1500);

        String currentUrl = changePwdPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/profile/") || currentUrl.contains("/account/"),
                "Sau khi đổi mật khẩu thành công phải redirect về profile. URL: " + currentUrl);
        Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                "Sau khi đổi mật khẩu không được bị logout. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // CPW-002: Sau khi đổi mật khẩu, đăng nhập bằng mật khẩu mới
    // ----------------------------------------------------------------
    @Test(priority = 2, dependsOnMethods = "CPW001_ChangePasswordSuccess")
    public void CPW002_LoginWithNewPasswordAfterChange() {
        HomePage homePage = new HomePage();
        homePage.open();
        homePage.logout();
        sleep(1000);

        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, TEMP_PASSWORD);
        sleep(1000);

        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                "Phải đăng nhập thành công bằng mật khẩu mới. URL: " + currentUrl);
        Assert.assertTrue(loginPage.isLoggedIn(),
                "Phải đang đăng nhập sau khi dùng mật khẩu mới.");
    }

    // ----------------------------------------------------------------
    // CPW-003: Sau khi đổi mật khẩu, mật khẩu cũ không còn hợp lệ
    // ----------------------------------------------------------------
    @Test(priority = 3, dependsOnMethods = "CPW002_LoginWithNewPasswordAfterChange")
    public void CPW003_OldPasswordInvalidAfterChange() {
        HomePage homePage = new HomePage();
        homePage.open();
        homePage.logout();
        sleep(1000);

        // Thử đăng nhập bằng mật khẩu cũ → phải thất bại
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi đăng nhập bằng mật khẩu cũ sau khi đã đổi. Actual: " + errorMsg);

        // Đổi lại mật khẩu về Constant.PASSWORD để không ảnh hưởng các TC khác
        loginPage.login(Constant.USERNAME, TEMP_PASSWORD);
        sleep(1000);
        ChangePasswordPage changePwdPage = new ChangePasswordPage();
        changePwdPage.open();
        changePwdPage.changePassword(TEMP_PASSWORD, Constant.PASSWORD, Constant.PASSWORD);
        sleep(1500);
    }

    // ----------------------------------------------------------------
    // CPW-004: Nhập sai mật khẩu cũ
    // ----------------------------------------------------------------
    @Test
    public void CPW004_WrongOldPassword() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword("WrongPass123", "NewPass@123", "NewPass@123");
        sleep(1000);

        String errorMsg = changePwdPage.getErrorMessage();
        Assert.assertEquals(errorMsg, "Mật khẩu cũ không chính xác",
                "Sai message lỗi. Actual: " + errorMsg);
        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-005: Mật khẩu mới và xác nhận không khớp
    // ----------------------------------------------------------------
    @Test
    public void CPW005_NewPasswordMismatch() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, "NewPass@123", "DiffPass@456");
        sleep(1000);

        String errorMsg = changePwdPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi mật khẩu mới và xác nhận không khớp. Actual: " + errorMsg);
        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-006: Để trống mật khẩu cũ
    // ----------------------------------------------------------------
    @Test
    public void CPW006_EmptyOldPassword() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword("", "NewPass@123", "NewPass@123");
        sleep(500);

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi để trống mật khẩu cũ. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-007: Để trống mật khẩu mới
    // ----------------------------------------------------------------
    @Test
    public void CPW007_EmptyNewPassword() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, "", "NewPass@123");
        sleep(500);

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi để trống mật khẩu mới. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-008: Để trống xác nhận mật khẩu
    // ----------------------------------------------------------------
    @Test
    public void CPW008_EmptyConfirmPassword() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, "NewPass@123", "");
        sleep(500);

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi để trống xác nhận. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-009: Để trống tất cả 3 trường
    // ----------------------------------------------------------------
    @Test
    public void CPW009_AllFieldsEmpty() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword("", "", "");
        sleep(500);

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi để trống tất cả. URL: " + changePwdPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // CPW-010: Mật khẩu mới trùng với mật khẩu cũ
    // ----------------------------------------------------------------
    @Test
    public void CPW010_NewPasswordSameAsOld() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        // Assumption: hệ thống không validate → đổi thành công
        changePwdPage.changePassword(Constant.PASSWORD, Constant.PASSWORD, Constant.PASSWORD);
        sleep(1000);

        String currentUrl = changePwdPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/") || changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang account sau khi submit. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // CPW-011: Mật khẩu mới ít hơn 6 ký tự
    // ----------------------------------------------------------------
    @Test
    public void CPW011_NewPasswordTooShort() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, "abc", "abc");
        sleep(1000);

        if (changePwdPage.isOnChangePasswordPage()) {
            // Có lỗi validation → đúng expected
            String errorMsg = changePwdPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(),
                    "Phải hiển thị lỗi khi mật khẩu mới quá ngắn. Actual: " + errorMsg);
        } else {
            // Không validate → đổi thành công, cần đổi lại
            changePwdPage.open();
            changePwdPage.changePassword("abc", Constant.PASSWORD, Constant.PASSWORD);
            sleep(1000);
            Assert.fail("[Assumption sai] Hệ thống đã chấp nhận mật khẩu < 6 ký tự. Đã đổi lại mật khẩu.");
        }
    }

    // ----------------------------------------------------------------
    // CPW-017: Session vẫn còn hiệu lực sau khi đổi mật khẩu thành công
    // ----------------------------------------------------------------
    @Test(priority = 4, dependsOnMethods = "CPW003_OldPasswordInvalidAfterChange")
    public void CPW017_SessionValidAfterPasswordChange() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
        sleep(1500);

        String currentUrl = changePwdPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                "Sau khi đổi mật khẩu không được bị logout (session phải còn hiệu lực). URL: " + currentUrl);
        Assert.assertTrue(changePwdPage.isLoggedIn(),
                "Phải vẫn đang đăng nhập sau khi đổi mật khẩu thành công.");

        // Đổi lại mật khẩu về Constant.PASSWORD
        changePwdPage.open();
        changePwdPage.changePassword(TEMP_PASSWORD, Constant.PASSWORD, Constant.PASSWORD);
        sleep(1500);
    }
}
