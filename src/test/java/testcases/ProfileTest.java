package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.ChangePasswordPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;
import pageobjects.ProfilePage;

/**
 * ProfileTest — theo TỔNG HỢP TEST CASE.xlsx (Sheet: TestAuto)
 *
 * PRF-001: Xem trang Thông tin cá nhân sau khi đăng nhập
 * PRF-002: Truy cập Thông tin cá nhân khi chưa đăng nhập
 * PRF-003: Dữ liệu profile hiển thị đúng với dữ liệu đã lưu
 * PRF-004: Cập nhật họ tên thành công
 * PRF-005: Cập nhật email hợp lệ
 * PRF-006: Cập nhật email sai định dạng
 * PRF-007: Cập nhật số điện thoại
 * PRF-008: Cập nhật giới tính
 * PRF-009: Để trống Họ và Tên rồi lưu
 * PRF-010: Cập nhật ngày sinh hợp lệ
 * PRF-011: Cập nhật ngày sinh trong tương lai (edge case)
 * PRF-013: Nhấn Lưu mà không thay đổi gì
 * PRF-014: Nhập họ tên với ký tự đặc biệt
 * PRF-015: Nhập họ tên vượt quá 150 ký tự
 * PRF-016: Click link 'Cập nhật' mật khẩu từ Thông tin cá nhân
 */
public class ProfileTest extends BaseTest {

    /** Helper: đăng nhập tài khoản chính và mở trang profile. */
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

    // ----------------------------------------------------------------
    // PRF-001: Xem trang Thông tin cá nhân sau khi đăng nhập
    // ----------------------------------------------------------------
    @Test
    public void PRF001_ProfilePageLoadsAfterLogin() {
        ProfilePage profilePage = loginAndOpenProfile();

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Phải ở trang profile sau khi đăng nhập. URL: " + profilePage.getCurrentUrl());
        // Kiểm tra form hiển thị đủ các field
        Assert.assertNotNull(profilePage.getLastName(),   "Field Họ phải hiển thị.");
        Assert.assertNotNull(profilePage.getFirstName(),  "Field Tên phải hiển thị.");
        Assert.assertNotNull(profilePage.getPhone(),      "Field SĐT phải hiển thị.");
        Assert.assertNotNull(profilePage.getEmail(),      "Field Email phải hiển thị.");
        Assert.assertNotNull(profilePage.getBirthday(),   "Field Ngày sinh phải hiển thị.");
    }

    // ----------------------------------------------------------------
    // PRF-002: Truy cập Thông tin cá nhân khi chưa đăng nhập
    // ----------------------------------------------------------------
    @Test
    public void PRF002_AccessProfileWithoutLogin() {
        ProfilePage profilePage = new ProfilePage();
        profilePage.open();

        String currentUrl = profilePage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/accounts/login/"),
                "Phải redirect về trang đăng nhập khi chưa đăng nhập. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // PRF-004: Cập nhật họ tên thành công
    // ----------------------------------------------------------------
    @Test
    public void PRF004_UpdateNameSuccess() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updateName("Trần", "Văn B");
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi lưu phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getLastName(), "Trần",
                "Họ phải được cập nhật thành 'Trần'.");
        Assert.assertEquals(profilePage.getFirstName(), "Văn B",
                "Tên phải được cập nhật thành 'Văn B'.");
    }

    // ----------------------------------------------------------------
    // PRF-005: Cập nhật email hợp lệ
    // ----------------------------------------------------------------
    @Test
    public void PRF005_UpdateEmailSuccess() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updateEmail("newemail@gmail.com");
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi cập nhật email phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getEmail(), "newemail@gmail.com",
                "Email phải được cập nhật thành 'newemail@gmail.com'.");
    }

    // ----------------------------------------------------------------
    // PRF-006: Cập nhật email sai định dạng 
    // ----------------------------------------------------------------
    @Test
    public void PRF006_UpdateEmailInvalidFormat() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updateEmail("notanemail");
        sleep(500);

        // Expected: phải hiển thị lỗi validation email
        // Actual: browser HTML5 validation ngăn submit → không có lỗi server-side
        // → TC này FAIL vì không có error message từ server
        String errorMsg = profilePage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "[FAIL] Phải hiển thị lỗi validation khi email sai định dạng. Actual: không có lỗi.");
    }

    // ----------------------------------------------------------------
    // PRF-007: Cập nhật số điện thoại
    // ----------------------------------------------------------------
    @Test
    public void PRF007_UpdatePhoneSuccess() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updatePhone("0987654321");
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi cập nhật SĐT phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getPhone(), "0987654321",
                "SĐT phải được cập nhật thành '0987654321'.");
    }

    // ----------------------------------------------------------------
    // PRF-008: Cập nhật giới tính
    // ----------------------------------------------------------------
    @Test
    public void PRF008_UpdateGender() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.selectGender("female");
        profilePage.clickSave();
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi cập nhật giới tính phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getSelectedGender(), "female",
                "Giới tính phải được cập nhật thành 'female'.");
    }

    // ----------------------------------------------------------------
    // PRF-009: Để trống Họ và Tên rồi lưu
    // ----------------------------------------------------------------
    @Test
    public void PRF009_UpdateWithEmptyName() {
        ProfilePage profilePage = loginAndOpenProfile();

        // CustomerForm có required=False → lưu thành công
        profilePage.updateName("", "");
        sleep(1000);

        Assert.assertTrue(profilePage.getCurrentUrl().contains("/account/"),
                "Sau khi lưu phải ở lại trang account. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getLastName(), "",   "Họ phải được lưu thành rỗng.");
        Assert.assertEquals(profilePage.getFirstName(), "", "Tên phải được lưu thành rỗng.");
    }

    // ----------------------------------------------------------------
    // PRF-010: Cập nhật ngày sinh hợp lệ
    // ----------------------------------------------------------------
    @Test
    public void PRF010_UpdateBirthdaySuccess() {
        ProfilePage profilePage = loginAndOpenProfile();

        profilePage.updateBirthday("1995-01-01");
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi cập nhật ngày sinh phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getBirthday(), "1995-01-01",
                "Ngày sinh phải được cập nhật thành '1995-01-01'.");
    }

    // ----------------------------------------------------------------
    // PRF-011: Cập nhật ngày sinh trong tương lai (edge case)
    // ----------------------------------------------------------------
    @Test
    public void PRF011_UpdateBirthdayFuture() {
        ProfilePage profilePage = loginAndOpenProfile();

        // Assumption: hệ thống không validate ngày sinh tương lai → lưu thành công
        profilePage.updateBirthday("2099-01-01");
        sleep(1000);

        // Cả 2 trường hợp (có/không validate) đều phải ở lại trang profile
        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Phải ở lại trang profile sau khi nhập ngày sinh tương lai. URL: " + profilePage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // PRF-013: Nhấn Lưu mà không thay đổi gì
    // ----------------------------------------------------------------
    @Test
    public void PRF013_SaveWithoutChanges() {
        ProfilePage profilePage = loginAndOpenProfile();

        String lastNameBefore  = profilePage.getLastName();
        String firstNameBefore = profilePage.getFirstName();
        String phoneBefore     = profilePage.getPhone();

        profilePage.clickSave();
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi lưu phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getLastName(), lastNameBefore,
                "Họ không được thay đổi khi lưu mà không chỉnh sửa.");
        Assert.assertEquals(profilePage.getFirstName(), firstNameBefore,
                "Tên không được thay đổi khi lưu mà không chỉnh sửa.");
        Assert.assertEquals(profilePage.getPhone(), phoneBefore,
                "SĐT không được thay đổi khi lưu mà không chỉnh sửa.");
    }

    // ----------------------------------------------------------------
    // PRF-014: Nhập họ tên với ký tự đặc biệt
    // ----------------------------------------------------------------
    @Test
    public void PRF014_UpdateNameWithSpecialChars() {
        ProfilePage profilePage = loginAndOpenProfile();

        // Assumption: CharField không validate ký tự đặc biệt → lưu thành công
        profilePage.updateName("Nguyễn@#$", "Test");
        sleep(1000);

        Assert.assertTrue(profilePage.isOnProfilePage(),
                "Sau khi lưu phải redirect về profile. URL: " + profilePage.getCurrentUrl());
        Assert.assertEquals(profilePage.getLastName(), "Nguyễn@#$",
                "Họ với ký tự đặc biệt phải được lưu thành công.");
    }

    // ----------------------------------------------------------------
    // PRF-015: Nhập họ tên vượt quá 150 ký tự
    // ----------------------------------------------------------------
    @Test
    public void PRF015_UpdateNameExceeds150Chars() {
        ProfilePage profilePage = loginAndOpenProfile();

        String longName = "A".repeat(151);
        profilePage.updateName(longName, "Test");
        sleep(1000);

        // Expected: hiển thị lỗi validation max_length=150
        String errorMsg = profilePage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "[BUG] Phải hiển thị lỗi khi họ vượt quá 150 ký tự. Actual: không có lỗi.");
    }

    // ----------------------------------------------------------------
    // PRF-016: Click link 'Cập nhật' mật khẩu từ Thông tin cá nhân
    // ----------------------------------------------------------------
    @Test
    public void PRF016_NavigateToChangePassword() {
        ProfilePage profilePage = loginAndOpenProfile();

        ChangePasswordPage changePwdPage = profilePage.gotoChangePassword();

        Assert.assertTrue(changePwdPage.isOnChangePasswordPage(),
                "Phải chuyển sang trang Thay đổi mật khẩu. URL: " + changePwdPage.getCurrentUrl());
    }
}
