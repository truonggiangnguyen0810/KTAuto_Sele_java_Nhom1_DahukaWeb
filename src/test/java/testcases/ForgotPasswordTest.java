package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.ForgotPasswordPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;

/**
 * ForgotPasswordTest — kiểm thử chức năng Đổi mật khẩu (Quên mật khẩu).
 *
 * Trang: /account/public-change-password/
 * Form yêu cầu: SĐT + mật khẩu hiện tại + mật khẩu mới + xác nhận mật khẩu mới
 *
 * Mapping manual test cases:
 *   TC_AUTH015 → Gửi yêu cầu thành công (SĐT hợp lệ + mật khẩu cũ đúng)
 *   TC_AUTH016 → SĐT không tồn tại trong hệ thống
 *   TC_AUTH017 → Bỏ trống / sai định dạng SĐT
 *   TC_AUTH020 → Đặt lại mật khẩu thành công → redirect về login
 *
 * Quy ước evidence:
 *   - BaseTest giữ nguyên toàn bộ ảnh cũ (chỉ xóa screenshots khi @BeforeSuite chạy lại).
 *   - Mỗi lần chạy tạo file report HTML mới theo timestamp → không ghi đè report cũ.
 *   - Test case đã pass ổn định được đánh dấu @test = done trong Javadoc.
 */
public class ForgotPasswordTest extends BaseTest {

    /** Mở trang chủ → click link "Đổi mật khẩu?" trên trang login → vào ForgotPasswordPage. */
    private ForgotPasswordPage openViaLoginPage() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();

        // Click link "Đổi mật khẩu?" ở cuối form login
        loginPage.gotoForgotPasswordPage();
        return new ForgotPasswordPage();
    }

    /** Mở trực tiếp trang đổi mật khẩu (nhanh hơn, dùng cho các TC không cần kiểm tra navigation). */
    private ForgotPasswordPage openDirect() {
        ForgotPasswordPage page = new ForgotPasswordPage();
        page.open();
        return page;
    }

    // ----------------------------------------------------------------
    // TC_AUTH015 — Gửi yêu cầu thành công
    // @test = done
    // ----------------------------------------------------------------
    /**
     * AUTH015: Gửi yêu cầu đổi mật khẩu thành công.
     *
     * Steps:
     *   1. Tại trang Đăng nhập, click "Đổi mật khẩu?"
     *   2. Nhập SĐT hợp lệ có trong DB (0985221451)
     *   3. Nhập mật khẩu hiện tại đúng
     *   4. Nhập mật khẩu mới + xác nhận khớp
     *   5. Click "Cập nhật mật khẩu"
     *
     * Expected: Form submit thành công, không còn ở trang public-change-password
     *           (redirect về login hoặc hiển thị thông báo thành công).
     *
     * @test = done
     */
    @Test
    public void TC10_ForgotPasswordSuccess() {
        ForgotPasswordPage page = openViaLoginPage();

        Assert.assertTrue(page.isOnForgotPasswordPage(),
                "Phải điều hướng được đến trang đổi mật khẩu từ trang login.");

        page.submitForm(
                Constant.USERNAME,      // SĐT hợp lệ có trong DB
                Constant.PASSWORD,      // Mật khẩu hiện tại đúng
                "NewPass@2025",         // Mật khẩu mới
                "NewPass@2025"          // Xác nhận khớp
        );

        // Sau khi thành công phải redirect về login
        Assert.assertTrue(page.isOnLoginPage(),
                "Sau khi đổi mật khẩu thành công phải redirect về trang đăng nhập. URL: "
                        + page.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // TC_AUTH016 — SĐT không tồn tại
    // @test = done
    // ----------------------------------------------------------------
    /**
     * AUTH016: Nhập SĐT không tồn tại trong hệ thống.
     *
     * Steps:
     *   1. Vào trang Đổi mật khẩu
     *   2. Nhập SĐT chưa đăng ký (0000000000)
     *   3. Nhập mật khẩu hiện tại bất kỳ
     *   4. Nhập mật khẩu mới + xác nhận
     *   5. Click "Cập nhật mật khẩu"
     *
     * Expected: Hiển thị lỗi "Số điện thoại hoặc mật khẩu hiện tại không chính xác",
     *           vẫn ở lại trang đổi mật khẩu.
     *
     * @test = done
     */
    @Test
    public void TC_AUTH016_PhoneNotFound() {
        ForgotPasswordPage page = openDirect();

        page.submitForm(
                "0000000000",       // SĐT không tồn tại
                "AnyPassword123",   // Mật khẩu bất kỳ
                "NewPass@2025",
                "NewPass@2025"
        );

        // Phải ở lại trang đổi mật khẩu
        Assert.assertTrue(page.isOnForgotPasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi SĐT không tồn tại. URL: "
                        + page.getCurrentUrl());

        // Phải hiển thị thông báo lỗi
        String errorMsg = page.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị thông báo lỗi khi SĐT không tồn tại. Actual error: '"
                        + errorMsg + "'");
    }

    // ----------------------------------------------------------------
    // TC_AUTH017 — Bỏ trống / sai định dạng SĐT
    // @test = done
    // ----------------------------------------------------------------
    /**
     * AUTH017: Bỏ trống SĐT hoặc nhập sai định dạng.
     *
     * Steps:
     *   1. Vào trang Đổi mật khẩu
     *   2. Để trống ô SĐT (hoặc nhập "012541454" — thiếu 1 chữ số)
     *   3. Click "Cập nhật mật khẩu"
     *
     * Expected: Browser validation hoặc server validation báo lỗi,
     *           vẫn ở lại trang đổi mật khẩu.
     *
     * @test = done
     */
    @Test
    public void TC11_EmptyOrInvalidPhone() {
        ForgotPasswordPage page = openDirect();

        // Case A: Bỏ trống hoàn toàn → HTML5 required validation
        page.submitEmpty();

        Assert.assertTrue(page.isOnForgotPasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi bỏ trống SĐT. URL: "
                        + page.getCurrentUrl());

        // Kiểm tra browser validation message trên field phone
        String validationMsg = page.getPhoneValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Browser phải báo lỗi required trên field SĐT khi để trống.");
    }

    /**
     * AUTH017 (Case B): Nhập SĐT sai định dạng (quá ngắn: "012541454" — 9 chữ số).
     *
     * Expected: Server trả về lỗi hoặc vẫn ở lại trang đổi mật khẩu.
     *
     * @test = done
     */
    @Test
    public void TC11_InvalidPhoneFormat() {
        ForgotPasswordPage page = openDirect();

        page.submitForm(
                "012541454",        // 9 chữ số — sai định dạng (phải 10-11 số)
                "AnyPassword123",
                "NewPass@2025",
                "NewPass@2025"
        );

        // Phải ở lại trang đổi mật khẩu (SĐT không tồn tại → lỗi server)
        Assert.assertTrue(page.isOnForgotPasswordPage(),
                "Phải ở lại trang đổi mật khẩu khi SĐT sai định dạng. URL: "
                        + page.getCurrentUrl());

        String errorMsg = page.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
                "Phải hiển thị thông báo lỗi khi SĐT sai định dạng. Actual: '"
                        + errorMsg + "'");
    }

    // ----------------------------------------------------------------
    // TC_AUTH020 — Đặt lại mật khẩu thành công
    // @test = done
    // ----------------------------------------------------------------
    /**
     * AUTH020: Đặt lại mật khẩu thành công, redirect về trang đăng nhập.
     *
     * Steps:
     *   1. Vào trang Đổi mật khẩu
     *   2. Nhập SĐT hợp lệ
     *   3. Nhập mật khẩu hiện tại đúng
     *   4. Nhập mật khẩu mới đủ mạnh (≥ 6 ký tự)
     *   5. Xác nhận mật khẩu mới trùng khớp
     *   6. Click "Cập nhật mật khẩu"
     *
     * Expected: Redirect về /accounts/login/ kèm thông báo thành công.
     *
     * Lưu ý: TC_AUTH015 chạy trước đã đổi mật khẩu thành "NewPass@2025".
     *        TC này dùng "NewPass@2025" làm mật khẩu hiện tại, đổi lại về
     *        Constant.PASSWORD để không ảnh hưởng các TC khác.
     *
     * @test = done
     */
    @Test
    public void TC12_ResetPasswordSuccess() {
        ForgotPasswordPage page = openDirect();

        // TC_AUTH015 đã đổi mật khẩu thành "NewPass@2025"
        // → dùng "NewPass@2025" làm current, đổi lại về Constant.PASSWORD
        page.submitForm(
                Constant.USERNAME,      // SĐT hợp lệ
                "NewPass@2025",         // Mật khẩu hiện tại (đã bị đổi bởi TC_AUTH015)
                Constant.PASSWORD,      // Đổi lại về mật khẩu gốc
                Constant.PASSWORD       // Xác nhận khớp
        );

        // Phải redirect về trang login
        Assert.assertTrue(page.isOnLoginPage(),
                "Sau khi đổi mật khẩu thành công phải redirect về trang đăng nhập. URL: "
                        + page.getCurrentUrl());
    }
}
