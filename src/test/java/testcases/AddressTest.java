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

    @Test
    public void TC34_AddAddressWithEmptyFullName() {
        System.out.println("=================================================");
        System.out.println("TC34: BAT DAU TEST - THEM DIA CHI THIEU HO TEN");
        System.out.println("=================================================");
        
        // 1. Dang nhap va mo trang dia chi
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        System.out.println("TC34: [1] Da dang nhap va mo trang dia chi");
        
        // Dem so dia chi truoc khi them
        int countBefore = addressPage.getAddressCount();
        System.out.println("TC34: [2] So dia chi hien tai: " + countBefore);
        
        // 2. Mo popup them dia chi moi
        System.out.println("TC34: [3] Click nut 'Them dia chi'...");
        addressPage.clickAddNew();
        sleep(3000); // Doi popup hien thi
        System.out.println("TC34: [4] Popup da mo, bat dau dien form...");
        
        // 3. Dien FULL thong tin, TRU HO TEN
        String phone = "0823343533";
        String fullName = "";  // BO TRONG HO TEN
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "156jgndn";
        
        System.out.println("TC34: [5] Bat dau dien tung truong:");
        
        // Dien So dien thoai
        System.out.println("TC34:     - Dang dien So dien thoai: " + phone);
        addressPage.fillPhone(phone);
        sleep(500);
        System.out.println("TC34:     - Da dien So dien thoai");
        
        // BO TRONG Ho ten
        System.out.println("TC34:     - BO TRONG Ho ten (de test validation)");
        addressPage.fillFullName(fullName);
        sleep(500);
        System.out.println("TC34:     - Da bo trong Ho ten");
        
        // Chon Tinh/Thanh pho
        System.out.println("TC34:     - Dang chon Tinh/Thanh pho: " + province);
        addressPage.selectProvince(province);
        sleep(1500); // Doi load district
        System.out.println("TC34:     - Da chon Tinh/Thanh pho");
        
        // Chon Quan/Huyen
        System.out.println("TC34:     - Dang chon Quan/Huyen: " + district);
        addressPage.selectDistrict(district);
        sleep(1500); // Doi load ward
        System.out.println("TC34:     - Da chon Quan/Huyen");
        
        // Chon Phuong/Xa
        System.out.println("TC34:     - Dang chon Phuong/Xa: " + ward);
        addressPage.selectWard(ward);
        sleep(1000);
        System.out.println("TC34:     - Da chon Phuong/Xa");
        
        // Dien Dia chi chi tiet
        System.out.println("TC34:     - Dang dien Dia chi chi tiet: " + addressDetail);
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        System.out.println("TC34:     - Da dien Dia chi chi tiet");
        
        System.out.println("TC34: [6] DA DIEN XONG TAT CA TRUONG (TRU HO TEN)");
        
        // 4. Click nut "Xac nhan"
        System.out.println("TC34: [7] Click nut 'Xac nhan'...");
        addressPage.clickSubmit();
        sleep(2000);
        System.out.println("TC34: [8] Da click nut Xac nhan");
        
        // 5. Kiem tra thong bao loi validation
        System.out.println("TC34: [9] Kiem tra thong bao loi...");
        String validationMessage = addressPage.getFullNameValidationMessage();
        System.out.println("TC34:     - Validation HTML5: '" + validationMessage + "'");
        
        // Neu khong lay duoc validation message tu HTML5, kiem tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            System.out.println("TC34:     - Errorlist: '" + errorMessage + "'");
            validationMessage = errorMessage;
        }
        
        // PASS neu co thong bao loi
        System.out.println("TC34: [10] Ket qua kiem tra thong bao:");
        if (!validationMessage.isEmpty()) {
            System.out.println("TC34:      => CO THONG BAO LOI: '" + validationMessage + "'");
            System.out.println("TC34:      => PASS - He thong hien thi thong bao loi dung!");
        } else {
            System.out.println("TC34:      => KHONG CO THONG BAO LOI");
            System.out.println("TC34:      => FAIL - He thong phai hien thi 'Truong nay la bat buoc.'");
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC34: FAIL - Phai hien thi thong bao loi 'Truong nay la bat buoc.' khi de trong truong Ho ten.");
        
        // 6. Verify so dia chi khong thay doi
        System.out.println("TC34: [11] Kiem tra so dia chi...");
        try {
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(common.DriverManager.getDriver());
            actions.sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            sleep(1000);
        } catch (Exception e) {
            // Ignore
        }
        
        addressPage.open();
        sleep(1500);
        
        int countAfter = addressPage.getAddressCount();
        System.out.println("TC34:      - So dia chi truoc: " + countBefore);
        System.out.println("TC34:      - So dia chi sau: " + countAfter);
        
        if (countAfter == countBefore) {
            System.out.println("TC34:      => PASS - So dia chi khong doi (khong luu duoc)");
        } else {
            System.out.println("TC34:      => FAIL - So dia chi da thay doi!");
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC34: So dia chi phai giu nguyen. Truoc: " + countBefore + ", Sau: " + countAfter);
        
        System.out.println("=================================================");
        System.out.println("TC34: ===== PASS - TEST THANH CONG =====");
        System.out.println("TC34: 1. Co hien thi thong bao loi: YES");
        System.out.println("TC34: 2. Noi dung: '" + validationMessage + "'");
        System.out.println("TC34: 3. So dia chi khong doi: YES");
        System.out.println("=================================================");
    }
}
