package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.AddressPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;

/**
 * AddressTest — kiểm thử trang quản lý địa chỉ.
 *
 * TC29: Xem danh sách địa chỉ sau khi đăng nhập
 * TC30: Mở form thêm địa chỉ mới
 * TC31: Thêm địa chỉ với các trường bắt buộc để trống → hiển thị lỗi
 * TC32: Sửa địa chỉ đầu tiên
 * TC33: Xóa địa chỉ đầu tiên
 */
public class AddressTest extends BaseTest {

    /** Helper: đăng nhập và mở trang địa chỉ. */
    private AddressPage loginAndOpenAddress() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);
        AddressPage addressPage = new AddressPage();
        addressPage.open();
        return addressPage;
    }

    @Test
    public void TC29_AddressListLoadsAfterLogin() {
        AddressPage addressPage = loginAndOpenAddress();

        Assert.assertTrue(addressPage.isOnAddressListPage(),
                "Phải ở trang danh sách địa chỉ. URL: " + addressPage.getCurrentUrl());
    }

    @Test
    public void TC30_OpenAddAddressForm() {
        AddressPage addressPage = loginAndOpenAddress();

        addressPage.clickAddNew();
        sleep(500);

        Assert.assertTrue(addressPage.isOnAddressFormPage(),
                "Phải chuyển sang trang form thêm địa chỉ. URL: " + addressPage.getCurrentUrl());
    }

    @Test
    public void TC31_AddAddressWithEmptyFields() {
        AddressPage addressPage = loginAndOpenAddress();

        addressPage.clickAddNew();
        sleep(500);

        // Để trống tất cả các trường
        addressPage.fillAndSubmit("", "", "", "", "", "");
        sleep(500);

        // Phải hiển thị lỗi hoặc ở lại trang form
        Assert.assertTrue(addressPage.isOnAddressFormPage(),
                "Phải ở lại trang form khi để trống các trường bắt buộc.");
    }

    @Test
    public void TC32_EditFirstAddress() {
        AddressPage addressPage = loginAndOpenAddress();

        int countBefore = addressPage.getAddressCount();
        if (countBefore == 0) {
            Assert.fail("Không có địa chỉ nào để test. Cần thêm địa chỉ trước.");
        }

        addressPage.clickEdit(0);
        sleep(500);

        Assert.assertTrue(addressPage.isOnAddressFormPage(),
                "Phải chuyển sang trang form sửa địa chỉ. URL: " + addressPage.getCurrentUrl());
    }

    @Test
    public void TC33_DeleteFirstAddress() {
        AddressPage addressPage = loginAndOpenAddress();

        int countBefore = addressPage.getAddressCount();
        if (countBefore == 0) {
            Assert.fail("Không có địa chỉ nào để test. Cần thêm địa chỉ trước.");
        }

        addressPage.clickDelete(0);
        sleep(500);

        // Phải chuyển sang trang xác nhận xóa
        Assert.assertTrue(addressPage.getCurrentUrl().contains("/delete/"),
                "Phải chuyển sang trang xác nhận xóa. URL: " + addressPage.getCurrentUrl());

        addressPage.confirmDelete();
        sleep(1000);

        // Sau khi xóa → số địa chỉ giảm đi 1
        int countAfter = addressPage.getAddressCount();
        Assert.assertEquals(countAfter, countBefore - 1,
                "Số địa chỉ phải giảm đi 1 sau khi xóa.");
    }
}
