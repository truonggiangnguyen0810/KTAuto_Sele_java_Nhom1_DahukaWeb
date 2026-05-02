package testcases;

import common.Constant;
import common.Utilities;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.HomePage;
import pageobjects.RegisterPage;

/**
 * RegisterTest — kiểm thử chức năng Đăng ký.
 *
 * TC06: Đăng ký thành công với thông tin hợp lệ
 * TC07: Đăng ký với SĐT đã tồn tại
 * TC08: Đăng ký với mật khẩu và xác nhận không khớp
 * TC09: Đăng ký với các trường bắt buộc để trống
 * TC10: Đăng ký với SĐT không hợp lệ
 */
public class RegisterTest extends BaseTest {

    /** Mở trang chủ → vào trang Register. */
    private RegisterPage openRegisterPage() {
        HomePage homePage = new HomePage();
        homePage.open();
        // Link "Đăng ký" chỉ có trên trang login → phải vào login trước
        return homePage.gotoLoginPage().gotoRegisterPage();
    }

    // ----------------------------------------------------------------
    // TC06 — Đăng ký thành công
    // ----------------------------------------------------------------
    @Test
    public void TC06_RegisterSuccess() {
        RegisterPage registerPage = openRegisterPage();

        // Sinh SĐT ngẫu nhiên để tránh trùng
        String randomPhone = Utilities.generateRandomPhone();
        registerPage.register("Nguyễn", "Test", randomPhone, "ValidPass@123", "ValidPass@123");

        // Sau khi đăng ký thành công → redirect về trang chủ hoặc login
        String currentUrl = registerPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/accounts/signup/"),
                "Sau khi đăng ký thành công không được ở lại trang signup. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // TC07 — SĐT đã tồn tại
    // ----------------------------------------------------------------
    @Test
    public void TC07_RegisterWithExistingPhone() {
        RegisterPage registerPage = openRegisterPage();

        // Dùng SĐT đã tồn tại trong hệ thống
        registerPage.register("Nguyễn", "Test", Constant.USERNAME, "ValidPass@123", "ValidPass@123");

        String errorMsg = registerPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi SĐT đã tồn tại. Actual: " + errorMsg);
        Assert.assertTrue(registerPage.isOnRegisterPage(),
                "Phải ở lại trang đăng ký khi SĐT đã tồn tại.");
    }

    // ----------------------------------------------------------------
    // TC08 — Mật khẩu và xác nhận không khớp
    // ----------------------------------------------------------------
    @Test
    public void TC08_RegisterWithPasswordMismatch() {
        RegisterPage registerPage = openRegisterPage();

        String randomPhone = Utilities.generateRandomPhone();
        registerPage.register("Nguyễn", "Test", randomPhone, "ValidPass@123", "DifferentPass@456");

        String errorMsg = registerPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi mật khẩu không khớp. Actual: " + errorMsg);
        Assert.assertTrue(registerPage.isOnRegisterPage(),
                "Phải ở lại trang đăng ký khi mật khẩu không khớp.");
    }

    // ----------------------------------------------------------------
    // TC09 — Để trống các trường bắt buộc
    // ----------------------------------------------------------------
    @Test
    public void TC09_RegisterWithEmptyRequiredFields() {
        RegisterPage registerPage = openRegisterPage();

        // Để trống tất cả
        registerPage.register("", "", "", "", "");

        // Phải ở lại trang đăng ký (browser validation hoặc server validation)
        Assert.assertTrue(registerPage.isOnRegisterPage(),
                "Phải ở lại trang đăng ký khi để trống các trường bắt buộc.");
    }

    // ----------------------------------------------------------------
    // TC10 — SĐT không hợp lệ (quá ngắn)
    // ----------------------------------------------------------------
    @Test
    public void TC10_RegisterWithInvalidPhone() {
        RegisterPage registerPage = openRegisterPage();

        registerPage.register("Nguyễn", "Test", "123", "ValidPass@123", "ValidPass@123");

        String errorMsg = registerPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi SĐT không hợp lệ. Actual: " + errorMsg);
        Assert.assertTrue(registerPage.isOnRegisterPage(),
                "Phải ở lại trang đăng ký khi SĐT không hợp lệ.");
    }
}
