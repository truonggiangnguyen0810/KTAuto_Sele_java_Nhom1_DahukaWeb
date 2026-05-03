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
 * Phương án D: try/finally đảm bảo cleanup luôn chạy dù TC pass hay fail.
 * Mật khẩu luôn được đổi lại về Constant.PASSWORD sau mỗi TC có đổi mật khẩu thật.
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
 */
public class ChangePasswordTest extends BaseTest {

    private static final String TEMP_PASSWORD = "NewPass@2026";

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    /** Đăng nhập bằng PASSWORD gốc và mở trang đổi mật khẩu. */
    private ChangePasswordPage loginAndOpenChangePwd() {
        return loginWithPwdAndOpenChangePwd(Constant.PASSWORD);
    }

    /** Đăng nhập bằng mật khẩu bất kỳ và mở trang đổi mật khẩu. */
    private ChangePasswordPage loginWithPwdAndOpenChangePwd(String password) {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, password);
        sleep(1000);
        ChangePasswordPage changePwdPage = new ChangePasswordPage();
        changePwdPage.open();
        return changePwdPage;
    }

    /**
     * Cleanup: đổi mật khẩu về Constant.PASSWORD bằng cách truy cập URL trực tiếp.
     * Không dùng UI navigation để tránh lỗi khi đang ở trạng thái đã/chưa đăng nhập.
     */
    private void resetPasswordToDefault(String currentPassword) {
        try {
            // Truy cập trực tiếp trang change-password (đang đăng nhập với currentPassword)
            ChangePasswordPage page = new ChangePasswordPage();
            page.open();
            sleep(500);
            page.changePassword(currentPassword, Constant.PASSWORD, Constant.PASSWORD);
            sleep(1000);
        } catch (Exception e) {
            System.err.println("[CLEANUP FAILED] Không thể đổi lại mật khẩu về mặc định: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // CPW-001: Đổi mật khẩu thành công
    // ----------------------------------------------------------------
    @Test(priority = 1)
    public void CPW001_ChangePasswordSuccess() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();
        try {
            changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
            sleep(1500);

            String currentUrl = changePwdPage.getCurrentUrl();
            Assert.assertTrue(
                    currentUrl.contains("/account/profile/") || currentUrl.contains("/account/"),
                    "Sau khi đổi mật khẩu thành công phải redirect về profile. URL: " + currentUrl);
            Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                    "Sau khi đổi mật khẩu không được bị logout. URL: " + currentUrl);
        } finally {
            // Luôn đổi lại về PASSWORD gốc dù assert pass hay fail
            resetPasswordToDefault(TEMP_PASSWORD);
        }
    }

    // ----------------------------------------------------------------
    // CPW-002: Sau khi đổi mật khẩu, đăng nhập bằng mật khẩu mới
    // ----------------------------------------------------------------
    @Test(priority = 2)
    public void CPW002_LoginWithNewPasswordAfterChange() {
        // Bước 1: Đổi mật khẩu sang TEMP
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();
        changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
        sleep(1500);

        try {
            // Bước 2: Logout
            HomePage homePage = new HomePage();
            homePage.open();
            sleep(500);
            homePage.logout();
            sleep(1000);

            // Bước 3: Đăng nhập bằng mật khẩu mới
            LoginPage loginPage = homePage.gotoLoginPage();
            loginPage.login(Constant.USERNAME, TEMP_PASSWORD);
            sleep(1000);

            String currentUrl = loginPage.getCurrentUrl();
            Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                    "Phải đăng nhập thành công bằng mật khẩu mới. URL: " + currentUrl);
            Assert.assertTrue(loginPage.isLoggedIn(),
                    "Phải đang đăng nhập sau khi dùng mật khẩu mới.");
        } finally {
            // Luôn đổi lại về PASSWORD gốc
            resetPasswordToDefault(TEMP_PASSWORD);
        }
    }

    // ----------------------------------------------------------------
    // CPW-003: Sau khi đổi mật khẩu, mật khẩu cũ không còn hợp lệ
    // ----------------------------------------------------------------
    @Test(priority = 3)
    public void CPW003_OldPasswordInvalidAfterChange() {
        // Bước 1: Đổi mật khẩu sang TEMP
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();
        changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
        sleep(1500);

        try {
            // Bước 2: Logout
            HomePage homePage = new HomePage();
            homePage.open();
            sleep(500);
            homePage.logout();
            sleep(1000);

            // Bước 3: Thử đăng nhập bằng mật khẩu cũ → phải thất bại
            LoginPage loginPage = homePage.gotoLoginPage();
            loginPage.login(Constant.USERNAME, Constant.PASSWORD);
            sleep(1000);

            String errorMsg = loginPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(),
                    "Phải hiển thị lỗi khi đăng nhập bằng mật khẩu cũ sau khi đã đổi. Actual: " + errorMsg);
        } finally {
            // Luôn đổi lại về PASSWORD gốc
            resetPasswordToDefault(TEMP_PASSWORD);
        }
    }

    // ----------------------------------------------------------------
    // CPW-004: Nhập sai mật khẩu cũ
    // ----------------------------------------------------------------
    @Test
    public void CPW004_WrongOldPassword() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword("WrongPass123", "NewPass@123", "NewPass@123");

        sleep(300);
        String errorMsg = changePwdPage.getErrorMessage();

        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi nhập sai mật khẩu cũ. Actual: " + errorMsg);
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

        // Mật khẩu mới = cũ → hệ thống có thể chấp nhận (không validate)
        // Nếu chấp nhận thì mật khẩu vẫn là PASSWORD → không cần cleanup
        changePwdPage.changePassword(Constant.PASSWORD, Constant.PASSWORD, Constant.PASSWORD);
        sleep(1000);

        String currentUrl = changePwdPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/") || changePwdPage.isOnChangePasswordPage(),
                "Phải ở lại trang account sau khi submit. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // CPW-011: Mật khẩu mới ít hơn 6 ký tự — TC này FAIL (bug: hệ thống không validate)
    // CSV: Kết quả thực tế = "Vẫn lưu mật khẩu thành công" → F
    // ----------------------------------------------------------------
    @Test
    public void CPW011_NewPasswordTooShort() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();

        changePwdPage.changePassword(Constant.PASSWORD, "abc", "abc");
        sleep(1000);

        if (changePwdPage.isOnChangePasswordPage()) {
            // Có lỗi validation → hệ thống validate đúng → PASS (không phải bug)
            String errorMsg = changePwdPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(),
                    "Phải hiển thị lỗi khi mật khẩu mới quá ngắn. Actual: " + errorMsg);
        } else {
            // Hệ thống KHÔNG validate → chấp nhận mật khẩu "abc" → đây là BUG
            // TC này phải FAIL theo CSV (F)
            // Cleanup: đổi lại mật khẩu về Constant.PASSWORD
            try {
                resetPasswordToDefault("abc");
            } catch (Exception ignored) {
                // Nếu cleanup fail, in ra console
                System.err.println("[CPW-011 CLEANUP] Không thể đổi lại mật khẩu từ 'abc'");
            }
            // Assert fail để TC được đánh dấu FAIL trong report
            Assert.fail("[BUG - CPW-011] Hệ thống đã chấp nhận mật khẩu < 6 ký tự ('abc'). "
                    + "Kết quả thực tế: lưu thành công. Kết quả mong đợi: hiển thị lỗi validation.");
        }
    }

    // ----------------------------------------------------------------
    // CPW-017: Session vẫn còn hiệu lực sau khi đổi mật khẩu thành công
    // ----------------------------------------------------------------
    @Test(priority = 4)
    public void CPW017_SessionValidAfterPasswordChange() {
        ChangePasswordPage changePwdPage = loginAndOpenChangePwd();
        try {
            changePwdPage.changePassword(Constant.PASSWORD, TEMP_PASSWORD, TEMP_PASSWORD);
            sleep(1500);

            // Kiểm tra vẫn đang đăng nhập (session còn hiệu lực)
            String currentUrl = changePwdPage.getCurrentUrl();
            Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                    "Sau khi đổi mật khẩu không được bị logout. URL: " + currentUrl);
            Assert.assertTrue(changePwdPage.isLoggedIn(),
                    "Phải vẫn đang đăng nhập sau khi đổi mật khẩu thành công.");
        } finally {
            // Luôn đổi lại về PASSWORD gốc
            resetPasswordToDefault(TEMP_PASSWORD);
        }
    }
}
