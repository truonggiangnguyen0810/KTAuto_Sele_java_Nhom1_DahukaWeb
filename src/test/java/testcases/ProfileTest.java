package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.ChangePasswordPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;
import pageobjects.ProfilePage;

/**
 * ProfileTest — kiểm thử trang thông tin cá nhân và đổi mật khẩu.
 *
 * TC24: Xem trang profile sau khi đăng nhập
 * TC25: Cập nhật họ tên thành công
 * TC26: Mở trang đổi mật khẩu từ profile
 * TC27: Đổi mật khẩu với mật khẩu cũ sai → hiển thị lỗi
 * TC28: Đổi mật khẩu với confirm không khớp → hiển thị lỗi
 */
public class ProfileTest extends BaseTest {

    /** Helper: đăng nhập và mở trang profile. */
    private ProfilePage loginAndOpenProfile() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);
        ProfilePage profilePage = new ProfilePage();
        profilePage.open();
        return profilePage;
    }

    @Test
    public void TC24_ProfilePageLoadsAfterLogin() {
        ProfilePage profilePage = loginAndOpenProfile();

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Phải ở trang profile sau khi đăng nhập. URL: " + profilePage.getCurrentUrl());
    }

    @Test
    public void TC25_UpdateNameSuccess() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updateName("Nguyễn", "Admin");
        sleep(1000);

        // Sau khi lưu → vẫn ở trang profile hoặc redirect về profile
        Assert.assertTrue(profilePage.getCurrentUrl().contains("/account/"),
                "Sau khi cập nhật phải ở lại trang account. URL: " + profilePage.getCurrentUrl());
    }

    @Test
    public void TC26_NavigateToChangePassword() {
        ProfilePage profilePage = loginAndOpenProfile();

        ChangePasswordPage changePwdPage = profilePage.gotoChangePassword();

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải chuyển sang trang đổi mật khẩu. URL: " + changePwdPage.getCurrentUrl());
    }

    @Test
    public void TC27_ChangePasswordWithWrongOldPassword() {
        ProfilePage profilePage = loginAndOpenProfile();
        ChangePasswordPage changePwdPage = profilePage.gotoChangePassword();

        changePwdPage.changePassword("SaiMatKhauCu@999", "NewPass@123456", "NewPass@123456");
        sleep(1000);

        String errorMsg = changePwdPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi nhập sai mật khẩu cũ. Actual: " + errorMsg);
    }

    @Test
    public void TC28_ChangePasswordWithConfirmMismatch() {
        ProfilePage profilePage = loginAndOpenProfile();
        ChangePasswordPage changePwdPage = profilePage.gotoChangePassword();

        changePwdPage.changePassword(Constant.PASSWORD, "NewPass@123456", "DifferentPass@789");
        sleep(1000);

        String errorMsg = changePwdPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị lỗi khi confirm password không khớp. Actual: " + errorMsg);
    }
}
