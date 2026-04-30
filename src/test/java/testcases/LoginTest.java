package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.HomePage;
import pageobjects.LoginPage;

/**
 * LoginTest — kiểm thử chức năng Đăng nhập.
 *
 * TC01: Đăng nhập thành công với tài khoản hợp lệ
 * TC02: Đăng nhập với số điện thoại để trống
 * TC03: Đăng nhập với mật khẩu để trống
 * TC04: Đăng nhập với mật khẩu sai
 * TC05: Đăng nhập với tài khoản không tồn tại
 */
public class LoginTest extends BaseTest {

    /** Mở trang chủ rồi điều hướng sang trang Login. */
    private LoginPage openLoginPage() {
        HomePage homePage = new HomePage();
        homePage.open();
        return homePage.gotoLoginPage();
    }

    // ----------------------------------------------------------------
    // TC01 — Đăng nhập thành công
    // ----------------------------------------------------------------
    @Test
    public void TC01_LoginSuccess() {
        LoginPage loginPage = openLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);

        // Sau khi đăng nhập thành công → redirect về trang chủ, URL không còn /login/
        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertFalse(currentUrl.contains("/accounts/login/"),
                "Sau khi đăng nhập thành công không được ở lại trang login. URL: " + currentUrl);

        // Kiểm tra icon giỏ hàng xuất hiện (chỉ hiện khi đã đăng nhập)
        Assert.assertTrue(loginPage.isLoggedIn(),
                "Sau khi đăng nhập thành công phải hiển thị icon giỏ hàng.");
    }

    // ----------------------------------------------------------------
    // TC02 — Để trống số điện thoại
    // ----------------------------------------------------------------
    @Test
    public void TC02_LoginWithEmptyPhone() {
        LoginPage loginPage = openLoginPage();
        loginPage.login("", Constant.PASSWORD);

        // Browser validation hoặc server trả về lỗi → vẫn ở trang login
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Phải ở lại trang login khi để trống số điện thoại.");
    }

    // ----------------------------------------------------------------
    // TC03 — Để trống mật khẩu
    // ----------------------------------------------------------------
    @Test
    public void TC03_LoginWithEmptyPassword() {
        LoginPage loginPage = openLoginPage();
        loginPage.login(Constant.USERNAME, "");

        // Browser validation hoặc server trả về lỗi → vẫn ở trang login
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "Phải ở lại trang login khi để trống mật khẩu.");
    }

    // ----------------------------------------------------------------
    // TC04 — Mật khẩu sai
    // ----------------------------------------------------------------
    @Test
    public void TC04_LoginWithWrongPassword() {
        LoginPage loginPage = openLoginPage();
        loginPage.login(Constant.USERNAME, "SaiMatKhau999");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị thông báo lỗi khi nhập sai mật khẩu. Actual: " + errorMsg);
    }

    // ----------------------------------------------------------------
    // TC05 — Tài khoản không tồn tại
    // ----------------------------------------------------------------
    @Test
    public void TC05_LoginWithNonExistentAccount() {
        LoginPage loginPage = openLoginPage();
        loginPage.login("0999999999", "SomePassword123");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị thông báo lỗi khi tài khoản không tồn tại. Actual: " + errorMsg);
    }
}
