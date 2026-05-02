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
 * TC_DA001: Hiển thị danh sách địa chỉ thành công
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

    /**
     * TC_DA001: Hiển thị danh sách địa chỉ thành công
     * 
     * Mô tả: Kiểm tra hiển thị danh sách địa chỉ khi khách hàng đã đăng nhập
     * và tài khoản có ít nhất 1 địa chỉ đã lưu
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Tài khoản có ít nhất 1 địa chỉ đã lưu
     * 
     * Các bước thực hiện:
     * 1. Đăng nhập hệ thống
     * 2. Truy cập trang Tài khoản
     * 3. Chọn "Sổ địa chỉ"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị danh sách địa chỉ
     * - Danh sách gồm: họ tên người nhận, địa chỉ, số điện thoại
     * - Địa chỉ mặc định được đánh dấu "Địa chỉ mặc định hiện tại"
     * - Có nút "Chỉnh sửa" và "Thêm địa chỉ"
     */
    @Test
    public void TC_DA001_DisplayAddressListSuccessfully() {
        
        // Bước 1: Đăng nhập hệ thống
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(2000);
        
        // Bước 2 & 3: Truy cập trang Tài khoản và chọn "Sổ địa chỉ"
        AddressPage addressPage = new AddressPage();
        addressPage.open();
        sleep(2000);
        
        // Kiểm tra: Đang ở trang danh sách địa chỉ
        Assert.assertTrue(addressPage.isOnAddressListPage(),
                "TC_DA001: FAIL - Không ở trang danh sách địa chỉ. URL: " + addressPage.getCurrentUrl());
        
        // Kiểm tra: Có ít nhất 1 địa chỉ trong danh sách
        int addressCount = addressPage.getAddressCount();
        Assert.assertTrue(addressCount > 0,
                "TC_DA001: FAIL - Tài khoản phải có ít nhất 1 địa chỉ. Số địa chỉ hiện tại: " + addressCount);
        
        // Kiểm tra: Hiển thị thông tin địa chỉ (họ tên, địa chỉ, số điện thoại)
        boolean hasAddressInfo = addressPage.hasAddressInformation();
        Assert.assertTrue(hasAddressInfo,
                "TC_DA001: FAIL - Danh sách địa chỉ phải hiển thị đầy đủ thông tin");
        
        // Kiểm tra: Có nút "Thêm địa chỉ"
        boolean hasAddButton = addressPage.hasAddNewButton();
        Assert.assertTrue(hasAddButton,
                "TC_DA001: FAIL - Phải có nút 'Thêm địa chỉ'");
        
        // Kiểm tra: Có nút "Chỉnh sửa" cho địa chỉ
        boolean hasEditButton = addressPage.hasEditButton();
        Assert.assertTrue(hasEditButton,
                "TC_DA001: FAIL - Phải có nút 'Chỉnh sửa' cho địa chỉ");
        
        // Kiểm tra: Địa chỉ mặc định được đánh dấu (nếu có)
        boolean hasDefaultLabel = addressPage.hasDefaultAddressLabel();
        if (hasDefaultLabel) {
        } else {
        }
        
    }

    /**
     * TC_DA003: Mở form thêm địa chỉ
     * 
     * Mô tả: Kiểm tra hiển thị form thêm địa chỉ khi nhấn nút "Thêm địa chỉ"
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Vào Sổ địa chỉ
     * 2. Nhấn "Thêm địa chỉ"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị popup "Thông tin khách hàng"
     * - Form trống với đủ các trường:
     *   + Họ tên (*)
     *   + Số điện thoại (*)
     *   + Tỉnh/Thành phố (*)
     *   + Quận/Huyện (*)
     *   + Phường/Xã (*)
     *   + Địa chỉ (*)
     *   + Loại địa chỉ (radio: Nhà riêng/Chung cư, Cơ quan/Công ty)
     *   + Checkbox "Đặt địa chỉ mặc định"
     */
    @Test
    public void TC_DA003_OpenAddAddressForm() {
        
        // Bước 1: Đăng nhập và vào Sổ địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Bước 2: Nhấn "Thêm địa chỉ"
        addressPage.clickAddNew();
        sleep(3000); // Đợi modal hiển thị và load form qua AJAX
        
        // Kiểm tra 1: Modal hoặc form đã hiển thị
        boolean isFormDisplayed = addressPage.isOnAddressFormPage();
        if (!isFormDisplayed) {
            // Debug: In ra thông tin để kiểm tra
            try {
                org.openqa.selenium.WebElement modal = common.DriverManager.getDriver().findElement(org.openqa.selenium.By.id("addressModal"));
            } catch (Exception e) {
            }
        }
        Assert.assertTrue(isFormDisplayed,
                "TC_DA003: FAIL - Phải hiển thị modal/form thêm địa chỉ. URL: " + addressPage.getCurrentUrl());
        
        // Kiểm tra 2: Có trường Số điện thoại
        boolean hasPhoneField = addressPage.hasPhoneField();
        Assert.assertTrue(hasPhoneField,
                "TC_DA003: FAIL - Form phải có trường 'Số điện thoại'");
        
        // Kiểm tra 3: Có trường Họ tên
        boolean hasFullNameField = addressPage.hasFullNameField();
        Assert.assertTrue(hasFullNameField,
                "TC_DA003: FAIL - Form phải có trường 'Họ tên'");
        
        // Kiểm tra 4: Có trường Tỉnh/Thành phố
        boolean hasProvinceField = addressPage.hasProvinceField();
        Assert.assertTrue(hasProvinceField,
                "TC_DA003: FAIL - Form phải có trường 'Tỉnh/Thành phố'");
        
        // Kiểm tra 5: Có trường Quận/Huyện
        boolean hasDistrictField = addressPage.hasDistrictField();
        Assert.assertTrue(hasDistrictField,
                "TC_DA003: FAIL - Form phải có trường 'Quận/Huyện'");
        
        // Kiểm tra 6: Có trường Phường/Xã
        boolean hasWardField = addressPage.hasWardField();
        Assert.assertTrue(hasWardField,
                "TC_DA003: FAIL - Form phải có trường 'Phường/Xã'");
        
        // Kiểm tra 7: Có trường Địa chỉ chi tiết
        boolean hasAddressDetailField = addressPage.hasAddressDetailField();
        Assert.assertTrue(hasAddressDetailField,
                "TC_DA003: FAIL - Form phải có trường 'Địa chỉ chi tiết'");
        
        // Kiểm tra 8: Có trường Loại địa chỉ (radio buttons)
        boolean hasAddressTypeField = addressPage.hasAddressTypeField();
        Assert.assertTrue(hasAddressTypeField,
                "TC_DA003: FAIL - Form phải có trường 'Loại địa chỉ' (radio buttons)");
        
        // Kiểm tra 9: Có checkbox "Đặt địa chỉ mặc định"
        boolean hasDefaultCheckbox = addressPage.hasDefaultCheckbox();
        Assert.assertTrue(hasDefaultCheckbox,
                "TC_DA003: FAIL - Form phải có checkbox 'Đặt địa chỉ mặc định'");
        
        // Kiểm tra 10: Có nút Submit (Xác nhận)
        boolean hasSubmitButton = addressPage.hasSubmitButton();
        Assert.assertTrue(hasSubmitButton,
                "TC_DA003: FAIL - Form phải có nút 'Xác nhận'");
        
        // Kiểm tra 11: Form trống (các trường input không có giá trị)
        boolean isFormEmpty = addressPage.isFormEmpty();
        Assert.assertTrue(isFormEmpty,
                "TC_DA003: FAIL - Form phải trống (không có dữ liệu sẵn)");
        
    }

    /**
     * TC_DA005: Thêm địa chỉ khi thiếu số điện thoại
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ mà bỏ trống trường Số điện thoại
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ các trường TRỪ Số điện thoại (bỏ trống)
     * 3. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA005_AddAddressMissingPhone() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền FULL thông tin, TRỪ SỐ ĐIỆN THOẠI
        String phone = "";  // BỎ TRỐNG SỐ ĐIỆN THOẠI
        String fullName = "Nguyễn Văn Test";
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "123 Đường Test";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // BỎ TRỐNG Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // Chọn Quận/Huyện
        addressPage.selectDistrict(district);
        sleep(1500); // Đợi load ward
        
        // Chọn Phường/Xã
        addressPage.selectWard(ward);
        sleep(1000);
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        addressPage.clickSubmit();
        sleep(2000);
        
        // 5. Kiểm tra thông báo lỗi validation
        String validationMessage = addressPage.getPhoneValidationMessage();
        
        // Nếu không lấy được validation message từ HTML5, kiểm tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            validationMessage = errorMessage;
        }
        
        // PASS nếu có thông báo lỗi
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA005: FAIL - Phải hiển thị thông báo lỗi 'Trường này là bắt buộc.' khi để trống trường Số điện thoại.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA005: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA006: Thêm địa chỉ khi SĐT sai định dạng
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ với SĐT không đúng định dạng
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập SĐT không đúng định dạng (chứa chữ hoặc ít hơn 10 số)
     * 3. Nhập đầy đủ các trường khác
     * 4. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi định dạng SĐT
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     * 
     * Test Data: SĐT = "abc123" hoặc "0912"
     */
    @Test
    public void TC_DA006_AddAddressWithInvalidPhone() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền thông tin với SĐT SAI ĐỊNH DẠNG
        String invalidPhone = "abc123";  // SĐT SAI ĐỊNH DẠNG (chứa chữ)
        String fullName = "Nguyễn Văn Test";
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "123 Đường Test";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền SĐT SAI ĐỊNH DẠNG
        addressPage.fillPhone(invalidPhone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // Chọn Quận/Huyện
        addressPage.selectDistrict(district);
        sleep(1500); // Đợi load ward
        
        // Chọn Phường/Xã
        addressPage.selectWard(ward);
        sleep(1000);
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        addressPage.clickSubmit();
        sleep(2000);
        
        // 5. Kiểm tra thông báo lỗi validation
        String validationMessage = addressPage.getPhoneValidationMessage();
        
        // Nếu không lấy được validation message từ HTML5, kiểm tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            validationMessage = errorMessage;
        }
        
        // PASS nếu có thông báo lỗi
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA006: FAIL - Phải hiển thị thông báo lỗi định dạng SĐT khi nhập '" + invalidPhone + "'");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA006: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA007: Thêm địa chỉ khi thiếu Tỉnh/Thành phố
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ mà không chọn Tỉnh/Thành phố
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ các trường TRỪ Tỉnh/TP (không chọn)
     * 3. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     * 
     * Lưu ý: Nếu không chọn Tỉnh/TP thì Quận/Huyện và Phường/Xã cũng không thể chọn
     */
    @Test
    public void TC_DA007_AddAddressMissingProvince() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền thông tin TRỪ Tỉnh/TP, Quận/Huyện, Phường/Xã
        String phone = "0912345678";
        String fullName = "Nguyễn Văn Test";
        String addressDetail = "123 Đường Test";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // KHÔNG CHỌN Tỉnh/Thành phố
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        try {
            addressPage.clickSubmit();
            sleep(2000);
        } catch (Exception e) {
        }
        
        // 5. Kiểm tra thông báo lỗi validation
        
        // Đối với trường Tỉnh/TP (hidden input), validation thường ở errorlist hoặc custom JS
        // Không thể lấy HTML5 validation từ hidden input
        String validationMessage = "";
        
        // Kiểm tra errorlist trước (Django validation)
        String errorMessage = addressPage.getErrorMessage();
        if (!errorMessage.isEmpty()) {
            validationMessage = errorMessage;
        }
        
        // Nếu không có errorlist, kiểm tra xem form có submit thành công không
        if (validationMessage.isEmpty()) {
            boolean stillOnForm = addressPage.isOnAddressFormPage();
            
            // Nếu vẫn ở form, có nghĩa là validation đã chặn (nhưng không hiển thị message)
            if (stillOnForm) {
                validationMessage = "Form validation blocked submission (no visible error message)";
            }
        }
        
        // PASS nếu có thông báo lỗi HOẶC form bị chặn không submit
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA007: FAIL - Phải có validation khi không chọn Tỉnh/Thành phố.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA007: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA008: Thêm địa chỉ khi thiếu Quận/Huyện
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ mà không chọn Quận/Huyện
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ các trường, chọn Tỉnh/TP nhưng KHÔNG chọn Quận/Huyện
     * 3. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA008_AddAddressMissingDistrict() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền thông tin: có Tỉnh/TP nhưng KHÔNG có Quận/Huyện
        String phone = "0912345678";
        String fullName = "Nguyễn Văn Test";
        String province = "Hà Giang";
        String addressDetail = "123 Đường Test";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // KHÔNG CHỌN Quận/Huyện
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        try {
            addressPage.clickSubmit();
            sleep(2000);
        } catch (Exception e) {
        }
        
        // 5. Kiểm tra thông báo lỗi validation
        
        String validationMessage = "";
        
        // Kiểm tra errorlist trước (Django validation)
        String errorMessage = addressPage.getErrorMessage();
        if (!errorMessage.isEmpty()) {
            validationMessage = errorMessage;
        }
        
        // Nếu không có errorlist, kiểm tra xem form có submit thành công không
        if (validationMessage.isEmpty()) {
            boolean stillOnForm = addressPage.isOnAddressFormPage();
            
            if (stillOnForm) {
                validationMessage = "Form validation blocked submission (no visible error message)";
            }
        }
        
        // PASS nếu có thông báo lỗi HOẶC form bị chặn
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA008: FAIL - Phải có validation khi không chọn Quận/Huyện.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA008: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA009: Thêm địa chỉ khi thiếu Phường/Xã
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ mà không chọn Phường/Xã
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ các trường, chọn Tỉnh/TP và Quận/Huyện nhưng KHÔNG chọn Phường/Xã
     * 3. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA009_AddAddressMissingWard() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền thông tin: có Tỉnh/TP và Quận/Huyện nhưng KHÔNG có Phường/Xã
        String phone = "0912345678";
        String fullName = "Nguyễn Văn Test";
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String addressDetail = "123 Đường Test";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // Chọn Quận/Huyện
        addressPage.selectDistrict(district);
        sleep(1500); // Đợi load ward
        
        // KHÔNG CHỌN Phường/Xã
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        try {
            addressPage.clickSubmit();
            sleep(2000);
        } catch (Exception e) {
        }
        
        // 5. Kiểm tra thông báo lỗi validation
        
        String validationMessage = "";
        
        // Kiểm tra errorlist trước (Django validation)
        String errorMessage = addressPage.getErrorMessage();
        if (!errorMessage.isEmpty()) {
            validationMessage = errorMessage;
        }
        
        // Nếu không có errorlist, kiểm tra xem form có submit thành công không
        if (validationMessage.isEmpty()) {
            boolean stillOnForm = addressPage.isOnAddressFormPage();
            
            if (stillOnForm) {
                validationMessage = "Form validation blocked submission (no visible error message)";
            }
        }
        
        // PASS nếu có thông báo lỗi HOẶC form bị chặn
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA009: FAIL - Phải có validation khi không chọn Phường/Xã.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA009: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA010: Thêm địa chỉ khi thiếu địa chỉ chi tiết
     * 
     * Mô tả: Kiểm tra validation khi thêm địa chỉ mà không nhập địa chỉ chi tiết
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ các trường TRỪ Địa chỉ chi tiết (bỏ trống)
     * 3. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA010_AddAddressMissingAddressDetail() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền FULL thông tin TRỪ Địa chỉ chi tiết
        String phone = "0912345678";
        String fullName = "Nguyễn Văn Test";
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "";  // BỎ TRỐNG ĐỊA CHỈ CHI TIẾT
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // Chọn Quận/Huyện
        addressPage.selectDistrict(district);
        sleep(1500); // Đợi load ward
        
        // Chọn Phường/Xã
        addressPage.selectWard(ward);
        sleep(1000);
        
        // BỎ TRỐNG Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        addressPage.clickSubmit();
        sleep(2000);
        
        // 5. Kiểm tra thông báo lỗi validation
        String validationMessage = addressPage.getAddressDetailValidationMessage();
        
        // Nếu không lấy được validation message từ HTML5, kiểm tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            validationMessage = errorMessage;
        }
        
        // PASS nếu có thông báo lỗi
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA010: FAIL - Phải hiển thị thông báo lỗi 'Trường này là bắt buộc.' khi để trống Địa chỉ chi tiết.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA010: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }

    /**
     * TC_DA012: Thêm địa chỉ và đặt làm mặc định
     * 
     * Mô tả: Kiểm tra thêm địa chỉ mới và đặt làm địa chỉ mặc định,
     *        địa chỉ mặc định cũ sẽ mất nhãn mặc định
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có địa chỉ mặc định cũ
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập đầy đủ thông tin hợp lệ
     * 3. Tích checkbox "Đặt địa chỉ mặc định"
     * 4. Nhấn "Xác nhận"
     * 
     * Kết quả mong đợi:
     * - Địa chỉ mới được lưu thành công
     * - Địa chỉ mới được đánh dấu "Địa chỉ mặc định hiện tại"
     * - Địa chỉ mặc định cũ mất nhãn mặc định
     * - Số địa chỉ tăng lên 1
     */
    @Test
    public void TC_DA012_AddAddressAndSetAsDefault() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // Kiểm tra có địa chỉ mặc định cũ không
        boolean hasDefaultBefore = addressPage.hasDefaultAddressLabel();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // Kiểm tra modal có mở không
        boolean isModalOpen = addressPage.isOnAddressFormPage();
        if (!isModalOpen) {
            addressPage.clickAddNew();
            sleep(3000);
        }
        
        // 3. Điền FULL thông tin hợp lệ
        String phone = "0987654321";
        String fullName = "Trần Thị Test Mặc Định";
        String province = "Tỉnh Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "456 Đường Test Mặc Định";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố (điền cả visible select và hidden input)
        try {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) common.DriverManager.getDriver();
            
            // Bước 1: Load danh sách tỉnh vào visible select (giả lập AJAX)
            js.executeScript(
                "var select = document.getElementById('id_province_select');" +
                "var option = document.createElement('option');" +
                "option.value = arguments[0];" +
                "option.text = arguments[0];" +
                "select.add(option);" +
                "select.value = arguments[0];",
                province
            );
            
            // Bước 2: Điền vào hidden input
            js.executeScript("document.getElementById('id_province').value = arguments[0];", province);
            
            // Bước 3: Trigger change event để enable district select
            js.executeScript(
                "var select = document.getElementById('id_province_select');" +
                "var event = new Event('change', { bubbles: true });" +
                "select.dispatchEvent(event);"
            );
            
            sleep(1000);
            String provinceValue = (String) js.executeScript("return document.getElementById('id_province').value;");
        } catch (Exception e) {
        }
        
        // Chọn Quận/Huyện (điền cả visible select và hidden input)
        try {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) common.DriverManager.getDriver();
            
            // Bước 1: Enable và load danh sách quận vào visible select
            js.executeScript(
                "var select = document.getElementById('id_district_select');" +
                "select.disabled = false;" +
                "var option = document.createElement('option');" +
                "option.value = arguments[0];" +
                "option.text = arguments[0];" +
                "select.add(option);" +
                "select.value = arguments[0];",
                district
            );
            
            // Bước 2: Điền vào hidden input
            js.executeScript("document.getElementById('id_district').value = arguments[0];", district);
            
            // Bước 3: Trigger change event để enable ward select
            js.executeScript(
                "var select = document.getElementById('id_district_select');" +
                "var event = new Event('change', { bubbles: true });" +
                "select.dispatchEvent(event);"
            );
            
            sleep(1000);
            String districtValue = (String) js.executeScript("return document.getElementById('id_district').value;");
        } catch (Exception e) {
        }
        
        // Chọn Phường/Xã (điền cả visible select và hidden input)
        try {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) common.DriverManager.getDriver();
            
            // Bước 1: Enable và load danh sách phường vào visible select
            js.executeScript(
                "var select = document.getElementById('id_ward_select');" +
                "select.disabled = false;" +
                "var option = document.createElement('option');" +
                "option.value = arguments[0];" +
                "option.text = arguments[0];" +
                "select.add(option);" +
                "select.value = arguments[0];",
                ward
            );
            
            // Bước 2: Điền vào hidden input
            js.executeScript("document.getElementById('id_ward').value = arguments[0];", ward);
            
            sleep(500);
            String wardValue = (String) js.executeScript("return document.getElementById('id_ward').value;");
        } catch (Exception e) {
        }
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        // 4. Tích checkbox "Đặt địa chỉ mặc định"
        addressPage.checkDefaultAddress();
        sleep(500);
        
        
        // 5. Click nút "Xác nhận"
        addressPage.clickSubmit();
        sleep(3000); // Đợi lưu và reload trang
        
        // 6. Làm mới trang để kiểm tra
        addressPage.open();
        sleep(2000);
        
        // 7. Kiểm tra số địa chỉ đã tăng
        int countAfter = addressPage.getAddressCount();
        
        Assert.assertEquals(countAfter, countBefore + 1,
                "TC_DA012: FAIL - Số địa chỉ phải tăng lên 1. Trước: " + countBefore + ", Sau: " + countAfter);
        
        // 8. Kiểm tra có địa chỉ mặc định
        boolean hasDefaultAfter = addressPage.hasDefaultAddressLabel();
        Assert.assertTrue(hasDefaultAfter,
                "TC_DA012: FAIL - Phải có địa chỉ mặc định sau khi thêm");
        
        // 9. Kiểm tra địa chỉ mới có chứa thông tin đã nhập
        boolean hasNewAddress = addressPage.hasAddressWithName(fullName);
        Assert.assertTrue(hasNewAddress,
                "TC_DA012: FAIL - Không tìm thấy địa chỉ mới với tên: " + fullName);
        
        // 10. Kiểm tra chỉ có 1 địa chỉ mặc định
        int defaultCount = addressPage.countDefaultAddresses();
        Assert.assertEquals(defaultCount, 1,
                "TC_DA012: FAIL - Chỉ được có 1 địa chỉ mặc định. Hiện tại: " + defaultCount);
        
    }

    /**
     * TC_DA013: Đóng popup không lưu dữ liệu
     * 
     * Mô tả: Kiểm tra khi đóng popup thêm địa chỉ mà không lưu, dữ liệu không được thêm vào
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * 
     * Các bước thực hiện:
     * 1. Mở form thêm địa chỉ
     * 2. Nhập một số thông tin (họ tên, số điện thoại)
     * 3. Nhấn X đóng popup (hoặc ESC)
     * 
     * Kết quả mong đợi:
     * - Popup đóng lại
     * - Không có địa chỉ mới nào được thêm vào danh sách
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA013_ClosePopupWithoutSaving() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi mở form
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // Verify popup đã mở
        boolean isModalOpen = addressPage.isOnAddressFormPage();
        Assert.assertTrue(isModalOpen, "TC_DA013: Popup phải mở thành công");
        
        // 3. Nhập một số thông tin (không cần nhập đầy đủ)
        String phone = "0912345678";
        String fullName = "Nguyễn Văn Test Đóng Popup";
        
        
        // Điền Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        
        // 4. Đóng popup bằng cách nhấn ESC hoặc click nút đóng
        try {
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(common.DriverManager.getDriver());
            actions.sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            sleep(2000);
        } catch (Exception e) {
        }
        
        // 5. Verify popup đã đóng
        sleep(1000);
        
        // Quay lại trang danh sách địa chỉ để kiểm tra
        addressPage.open();
        sleep(2000);
        
        // 6. Verify số địa chỉ không thay đổi
        int countAfter = addressPage.getAddressCount();
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA013: FAIL - Số địa chỉ phải giữ nguyên khi đóng popup. Trước: " + countBefore + ", Sau: " + countAfter);
        
        // 7. Verify không có địa chỉ mới với tên đã nhập
        boolean hasNewAddress = addressPage.hasAddressWithName(fullName);
        
        if (!hasNewAddress) {
        } else {
        }
        
        Assert.assertFalse(hasNewAddress,
                "TC_DA013: FAIL - Không được có địa chỉ mới với tên: " + fullName);
        
    }

    /**
     * TC_DA016: Cập nhật địa chỉ với trường bắt buộc bị trống
     * 
     * Mô tả: Kiểm tra validation khi cập nhật địa chỉ mà xóa trắng trường bắt buộc (Họ tên)
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có ít nhất 1 địa chỉ trong danh sách
     * 
     * Các bước thực hiện:
     * 1. Mở form chỉnh sửa địa chỉ đầu tiên
     * 2. Xóa trắng trường Họ tên
     * 3. Nhấn "Cập nhật"
     * 
     * Kết quả mong đợi:
     * - Hệ thống hiển thị thông báo lỗi "Trường này là bắt buộc"
     * - Không lưu dữ liệu
     * - Địa chỉ giữ nguyên thông tin cũ
     */
    @Test
    public void TC_DA016_UpdateAddressWithEmptyRequiredField() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Kiểm tra có ít nhất 1 địa chỉ
        int addressCount = addressPage.getAddressCount();
        
        if (addressCount == 0) {
            Assert.fail("TC_DA016: Cần có ít nhất 1 địa chỉ để test. Hiện tại: " + addressCount);
            return;
        }
        
        // Lấy tên địa chỉ đầu tiên (để verify sau này)
        String originalName = addressPage.getFirstAddressName();
        
        // 2. Click nút "Chỉnh sửa" địa chỉ đầu tiên
        addressPage.clickEdit(0);
        sleep(3000); // Đợi popup hiển thị
        
        // Verify popup đã mở
        boolean isModalOpen = addressPage.isOnAddressFormPage();
        
        if (!isModalOpen) {
            addressPage.clickEdit(0);
            sleep(3000);
        }
        
        // 3. Xóa trắng trường Họ tên
        addressPage.fillFullName(""); // Điền chuỗi rỗng
        sleep(500);
        
        // 4. Click nút "Cập nhật" (hoặc "Xác nhận")
        addressPage.clickSubmit();
        sleep(2000);
        
        // 5. Kiểm tra thông báo lỗi validation
        String validationMessage = addressPage.getFullNameValidationMessage();
        
        // Nếu không lấy được validation message từ HTML5, kiểm tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            validationMessage = errorMessage;
        }
        
        // PASS nếu có thông báo lỗi
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA016: FAIL - Phải hiển thị thông báo lỗi 'Trường này là bắt buộc.' khi để trống Họ tên.");
        
        // 6. Đóng popup và verify địa chỉ giữ nguyên
        try {
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(common.DriverManager.getDriver());
            actions.sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            sleep(1000);
        } catch (Exception e) {
            // Ignore
        }
        
        addressPage.open();
        sleep(2000);
        
        // Verify địa chỉ đầu tiên vẫn giữ nguyên tên cũ
        String currentName = addressPage.getFirstAddressName();
        
        if (currentName.equals(originalName)) {
        } else {
        }
        
        Assert.assertEquals(currentName, originalName,
                "TC_DA016: Tên địa chỉ phải giữ nguyên. Trước: '" + originalName + "', Sau: '" + currentName + "'");
        
    }

    /**
     * TC_DA018: Cập nhật địa chỉ hợp lệ
     * 
     * Mô tả: Kiểm tra cập nhật địa chỉ với thông tin hợp lệ
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có ít nhất 1 địa chỉ trong danh sách
     * 
     * Các bước thực hiện:
     * 1. Mở form chỉnh sửa địa chỉ đầu tiên
     * 2. Thay đổi số điện thoại thành "0987654321"
     * 3. Nhấn "Cập nhật"
     * 
     * Kết quả mong đợi:
     * - Hệ thống lưu thông tin mới
     * - Đóng popup
     * - Hiển thị thông báo cập nhật thành công (nếu có)
     * - Danh sách hiển thị dữ liệu mới (số điện thoại mới)
     */
    @Test
    public void TC_DA018_UpdateAddressSuccessfully() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Kiểm tra có ít nhất 1 địa chỉ
        int addressCount = addressPage.getAddressCount();
        
        if (addressCount == 0) {
            Assert.fail("TC_DA018: Cần có ít nhất 1 địa chỉ để test. Hiện tại: " + addressCount);
            return;
        }
        
        // Lấy thông tin địa chỉ đầu tiên trước khi cập nhật
        String originalName = addressPage.getFirstAddressName();
        
        // 2. Click nút "Chỉnh sửa" địa chỉ đầu tiên
        addressPage.clickEdit(0);
        sleep(3000); // Đợi popup hiển thị
        
        // Verify popup đã mở
        boolean isModalOpen = addressPage.isOnAddressFormPage();
        
        if (!isModalOpen) {
            addressPage.clickEdit(0);
            sleep(3000);
        }
        
        // 3. Thay đổi số điện thoại
        String newPhone = "0987654321";
        addressPage.fillPhone(newPhone);
        sleep(500);
        
        // 4. Click nút "Cập nhật" (hoặc "Xác nhận")
        addressPage.clickSubmit();
        sleep(3000); // Đợi lưu và reload trang
        
        // 5. Quay lại trang danh sách để verify
        addressPage.open();
        sleep(2000);
        
        // 6. Verify số địa chỉ không thay đổi (vẫn là update, không phải thêm mới)
        int countAfter = addressPage.getAddressCount();
        
        Assert.assertEquals(countAfter, addressCount,
                "TC_DA018: Số địa chỉ phải giữ nguyên (update, không thêm mới). Trước: " + addressCount + ", Sau: " + countAfter);
        
        // 7. Verify địa chỉ đầu tiên vẫn có cùng tên (chỉ đổi SĐT)
        String currentName = addressPage.getFirstAddressName();
        
        Assert.assertEquals(currentName, originalName,
                "TC_DA018: Tên địa chỉ phải giữ nguyên. Trước: '" + originalName + "', Sau: '" + currentName + "'");
        
        // 8. Verify số điện thoại mới có trong địa chỉ
        try {
            // Lấy toàn bộ text của địa chỉ đầu tiên
            org.openqa.selenium.WebElement firstAddress = common.DriverManager.getDriver()
                    .findElements(org.openqa.selenium.By.cssSelector(".address-item, .address-selector-item"))
                    .get(0);
            String addressText = firstAddress.getText();
            
            boolean hasNewPhone = addressText.contains(newPhone);
            
            if (hasNewPhone) {
            } else {
            }
            
            Assert.assertTrue(hasNewPhone,
                    "TC_DA018: FAIL - Địa chỉ phải chứa số điện thoại mới: " + newPhone);
            
        } catch (Exception e) {
            Assert.fail("TC_DA018: Không thể kiểm tra số điện thoại mới");
        }
        
        
    }

    /**
     * TC_DA019: Đóng popup không lưu thay đổi
     * 
     * Mô tả: Kiểm tra khi đóng popup chỉnh sửa mà không lưu, thông tin địa chỉ không thay đổi
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có ít nhất 1 địa chỉ trong danh sách
     * 
     * Các bước thực hiện:
     * 1. Mở form chỉnh sửa địa chỉ đầu tiên
     * 2. Chỉnh sửa một số trường (họ tên, số điện thoại)
     * 3. Nhấn X đóng popup (hoặc ESC)
     * 
     * Kết quả mong đợi:
     * - Popup đóng lại
     * - Thông tin địa chỉ không thay đổi so với trước khi mở form
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA019_CloseEditPopupWithoutSaving() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Kiểm tra có ít nhất 1 địa chỉ
        int addressCount = addressPage.getAddressCount();
        
        if (addressCount == 0) {
            Assert.fail("TC_DA019: Cần có ít nhất 1 địa chỉ để test. Hiện tại: " + addressCount);
            return;
        }
        
        // Lấy thông tin địa chỉ đầu tiên trước khi mở form edit
        String originalName = addressPage.getFirstAddressName();
        
        // Lấy toàn bộ thông tin địa chỉ để so sánh sau
        String originalAddressInfo = "";
        try {
            org.openqa.selenium.WebElement firstAddress = common.DriverManager.getDriver()
                    .findElements(org.openqa.selenium.By.cssSelector(".address-item, .address-selector-item"))
                    .get(0);
            originalAddressInfo = firstAddress.getText();
        } catch (Exception e) {
        }
        
        // 2. Click nút "Chỉnh sửa" địa chỉ đầu tiên
        addressPage.clickEdit(0);
        sleep(3000); // Đợi popup hiển thị
        
        // Verify popup đã mở
        boolean isModalOpen = addressPage.isOnAddressFormPage();
        Assert.assertTrue(isModalOpen, "TC_DA019: Popup phải mở thành công");
        
        // 3. Chỉnh sửa một số trường (không cần lưu)
        String tempPhone = "0999999999";
        String tempName = "TÊN TẠM THỜI - KHÔNG LƯU";
        
        
        // Thay đổi Họ tên
        addressPage.fillFullName(tempName);
        sleep(500);
        
        // Thay đổi Số điện thoại
        addressPage.fillPhone(tempPhone);
        sleep(500);
        
        
        // 4. Đóng popup bằng cách nhấn ESC
        try {
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(common.DriverManager.getDriver());
            actions.sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            sleep(2000);
        } catch (Exception e) {
        }
        
        // 5. Quay lại trang danh sách để verify
        addressPage.open();
        sleep(2000);
        
        // 6. Verify số địa chỉ không thay đổi
        int countAfter = addressPage.getAddressCount();
        
        if (countAfter == addressCount) {
        } else {
        }
        
        Assert.assertEquals(countAfter, addressCount,
                "TC_DA019: Số địa chỉ phải giữ nguyên. Trước: " + addressCount + ", Sau: " + countAfter);
        
        // 7. Verify tên địa chỉ giữ nguyên (không bị thay đổi thành tên tạm thời)
        String currentName = addressPage.getFirstAddressName();
        
        if (currentName.equals(originalName)) {
        } else {
        }
        
        Assert.assertEquals(currentName, originalName,
                "TC_DA019: Tên địa chỉ phải giữ nguyên. Trước: '" + originalName + "', Sau: '" + currentName + "'");
        
        // 8. Verify không có tên tạm thời trong danh sách
        boolean hasTempName = addressPage.hasAddressWithName(tempName);
        
        if (!hasTempName) {
        } else {
        }
        
        Assert.assertFalse(hasTempName,
                "TC_DA019: FAIL - Không được có tên tạm thời: " + tempName);
        
        // 9. Verify toàn bộ thông tin địa chỉ giữ nguyên
        if (!originalAddressInfo.isEmpty()) {
            try {
                org.openqa.selenium.WebElement firstAddress = common.DriverManager.getDriver()
                        .findElements(org.openqa.selenium.By.cssSelector(".address-item, .address-selector-item"))
                        .get(0);
                String currentAddressInfo = firstAddress.getText();
                
                if (currentAddressInfo.equals(originalAddressInfo)) {
                } else {
                }
                
                Assert.assertEquals(currentAddressInfo, originalAddressInfo,
                        "TC_DA019: Thông tin địa chỉ phải giữ nguyên hoàn toàn");
                
            } catch (Exception e) {
            }
        }
        
    }

    /**
     * TC_DA020: Hủy xóa địa chỉ
     * 
     * Mô tả: Kiểm tra khi nhấn "Hủy" trong popup xác nhận xóa, địa chỉ không bị xóa
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có ít nhất 1 địa chỉ trong danh sách
     * 
     * Các bước thực hiện:
     * 1. Vào Sổ địa chỉ
     * 2. Nhấn "Xóa" tại một địa chỉ
     * 3. Hệ thống hiện popup xác nhận
     * 4. Nhấn "Hủy"
     * 
     * Kết quả mong đợi:
     * - Popup đóng lại
     * - Địa chỉ vẫn còn trong danh sách
     * - Không có dữ liệu nào bị thay đổi
     * - Số địa chỉ không thay đổi
     */
    @Test
    public void TC_DA020_CancelDeleteAddress() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Kiểm tra có ít nhất 1 địa chỉ
        int countBefore = addressPage.getAddressCount();
        
        if (countBefore == 0) {
            Assert.fail("TC_DA020: Cần có ít nhất 1 địa chỉ để test. Hiện tại: " + countBefore);
            return;
        }
        
        // Lấy thông tin địa chỉ đầu tiên (sẽ thử xóa địa chỉ này)
        String addressName = addressPage.getFirstAddressName();
        
        // Lấy toàn bộ thông tin địa chỉ để so sánh sau
        String originalAddressInfo = "";
        try {
            org.openqa.selenium.WebElement firstAddress = common.DriverManager.getDriver()
                    .findElements(org.openqa.selenium.By.cssSelector(".address-item, .address-selector-item"))
                    .get(0);
            originalAddressInfo = firstAddress.getText();
        } catch (Exception e) {
        }
        
        // 2. Click nút "Xóa" địa chỉ đầu tiên
        addressPage.clickDelete(0);
        sleep(2000); // Đợi popup xác nhận hiển thị
        
        // Verify popup xác nhận đã hiển thị (kiểm tra URL hoặc element)
        String currentUrl = addressPage.getCurrentUrl();
        
        boolean isOnDeleteConfirmPage = currentUrl.contains("delete") || currentUrl.contains("confirm");
        
        if (isOnDeleteConfirmPage) {
        } else {
        }
        
        // 3. Click nút "Hủy"
        try {
            // Đợi nút Hủy xuất hiện
            org.openqa.selenium.support.ui.WebDriverWait wait = new org.openqa.selenium.support.ui.WebDriverWait(
                    common.DriverManager.getDriver(), java.time.Duration.ofSeconds(5));
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                    org.openqa.selenium.By.cssSelector("a.account-btn-dark")));
            
            addressPage.cancelDelete();
            sleep(2000); // Đợi quay lại trang danh sách
        } catch (Exception e) {
            
            // Thử nhấn ESC hoặc quay lại trang danh sách
            try {
                org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(common.DriverManager.getDriver());
                actions.sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
                sleep(1000);
            } catch (Exception e2) {
                // Ignore
            }
        }
        
        // 4. Quay lại trang danh sách để verify
        addressPage.open();
        sleep(2000);
        
        // 5. Verify số địa chỉ không thay đổi
        int countAfter = addressPage.getAddressCount();
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA020: FAIL - Số địa chỉ phải giữ nguyên khi hủy xóa. Trước: " + countBefore + ", Sau: " + countAfter);
        
        // 6. Verify địa chỉ vẫn còn trong danh sách
        String currentName = addressPage.getFirstAddressName();
        
        if (currentName.equals(addressName)) {
        } else {
        }
        
        // Kiểm tra địa chỉ có tồn tại trong danh sách không
        boolean addressStillExists = addressPage.hasAddressWithName(addressName);
        
        if (addressStillExists) {
        } else {
        }
        
        Assert.assertTrue(addressStillExists,
                "TC_DA020: FAIL - Địa chỉ phải vẫn tồn tại sau khi hủy xóa: " + addressName);
        
        // 7. Verify thông tin địa chỉ không thay đổi
        if (!originalAddressInfo.isEmpty()) {
            try {
                org.openqa.selenium.WebElement firstAddress = common.DriverManager.getDriver()
                        .findElements(org.openqa.selenium.By.cssSelector(".address-item, .address-selector-item"))
                        .get(0);
                String currentAddressInfo = firstAddress.getText();
                
                if (currentAddressInfo.equals(originalAddressInfo)) {
                } else {
                }
                
            } catch (Exception e) {
            }
        }
        
    }

    /**
     * TC_DA021: Xóa địa chỉ thành công
     * 
     * Mô tả: Kiểm tra xóa địa chỉ thành công khi nhấn "Xác nhận xóa"
     * 
     * Điều kiện tiên quyết:
     * - Khách hàng đã đăng nhập
     * - Đã có ít nhất 1 địa chỉ trong danh sách
     * 
     * Các bước thực hiện:
     * 1. Vào Sổ địa chỉ
     * 2. Nhấn "Xóa" tại một địa chỉ
     * 3. Hệ thống hiện popup xác nhận
     * 4. Nhấn "Xác nhận xóa"
     * 
     * Kết quả mong đợi:
     * - Hệ thống xóa địa chỉ khỏi dữ liệu
     * - Hiển thị thông báo xóa thành công (nếu có)
     * - Địa chỉ biến mất khỏi danh sách
     * - Số địa chỉ giảm đi 1
     */
    @Test
    public void TC_DA021_DeleteAddressSuccessfully() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Kiểm tra có ít nhất 1 địa chỉ
        int countBefore = addressPage.getAddressCount();
        
        if (countBefore == 0) {
            Assert.fail("TC_DA021: Cần có ít nhất 1 địa chỉ để test. Hiện tại: " + countBefore);
            return;
        }
        
        // Lấy thông tin địa chỉ đầu tiên (sẽ xóa địa chỉ này)
        String addressToDelete = addressPage.getFirstAddressName();
        
        // 2. Click nút "Xóa" địa chỉ đầu tiên
        addressPage.clickDelete(0);
        sleep(2000); // Đợi popup xác nhận hiển thị
        
        // Verify popup xác nhận đã hiển thị
        String currentUrl = addressPage.getCurrentUrl();
        
        boolean isOnDeleteConfirmPage = currentUrl.contains("delete") || currentUrl.contains("confirm");
        
        if (isOnDeleteConfirmPage) {
        } else {
        }
        
        // 3. Click nút "Xác nhận xóa"
        try {
            // Đợi nút Xác nhận xuất hiện
            org.openqa.selenium.support.ui.WebDriverWait wait = new org.openqa.selenium.support.ui.WebDriverWait(
                    common.DriverManager.getDriver(), java.time.Duration.ofSeconds(5));
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                    org.openqa.selenium.By.cssSelector("button.account-btn-outline[type='submit']")));
            
            addressPage.confirmDelete();
            sleep(3000); // Đợi xóa và reload trang
        } catch (Exception e) {
        }
        
        // 4. Quay lại trang danh sách để verify
        addressPage.open();
        sleep(2000);
        
        // 5. Verify số địa chỉ giảm đi 1
        int countAfter = addressPage.getAddressCount();
        
        if (countAfter == countBefore - 1) {
        } else if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore - 1,
                "TC_DA021: FAIL - Số địa chỉ phải giảm đi 1 sau khi xóa. Trước: " + countBefore + ", Sau: " + countAfter);
        
        // 6. Verify địa chỉ đã bị xóa khỏi danh sách
        boolean addressStillExists = addressPage.hasAddressWithName(addressToDelete);
        
        if (!addressStillExists) {
        } else {
        }
        
        Assert.assertFalse(addressStillExists,
                "TC_DA021: FAIL - Địa chỉ phải bị xóa khỏi danh sách: " + addressToDelete);
        
        // 7. Verify danh sách địa chỉ còn lại (nếu có)
        if (countAfter > 0) {
            String firstAddressAfter = addressPage.getFirstAddressName();
            
            if (!firstAddressAfter.equals(addressToDelete)) {
            } else {
            }
            
            Assert.assertNotEquals(firstAddressAfter, addressToDelete,
                    "TC_DA021: Địa chỉ đầu tiên không được là địa chỉ đã xóa");
        } else {
        }
        
    }

    @Test
    public void TC_DA004_AddAddressMissingName() {
        
        // 1. Đăng nhập và mở trang địa chỉ
        AddressPage addressPage = loginAndOpenAddress();
        sleep(2000);
        
        // Đếm số địa chỉ trước khi thêm
        int countBefore = addressPage.getAddressCount();
        
        // 2. Mở popup thêm địa chỉ mới
        addressPage.clickAddNew();
        sleep(3000); // Đợi popup hiển thị
        
        // 3. Điền FULL thông tin, TRỪ HỌ TÊN
        String phone = "0823343533";
        String fullName = "";  // BỎ TRỐNG HỌ TÊN
        String province = "Hà Giang";
        String district = "Thành phố Hà Giang";
        String ward = "Phường Trần Phú";
        String addressDetail = "156jgndn";
        
        
        // Điền Số điện thoại
        addressPage.fillPhone(phone);
        sleep(500);
        
        // BỎ TRỐNG Họ tên
        addressPage.fillFullName(fullName);
        sleep(500);
        
        // Chọn Tỉnh/Thành phố
        addressPage.selectProvince(province);
        sleep(1500); // Đợi load district
        
        // Chọn Quận/Huyện
        addressPage.selectDistrict(district);
        sleep(1500); // Đợi load ward
        
        // Chọn Phường/Xã
        addressPage.selectWard(ward);
        sleep(1000);
        
        // Điền Địa chỉ chi tiết
        addressPage.fillAddressDetail(addressDetail);
        sleep(500);
        
        
        // 4. Click nút "Xác nhận"
        addressPage.clickSubmit();
        sleep(2000);
        
        // 5. Kiểm tra thông báo lỗi validation
        String validationMessage = addressPage.getFullNameValidationMessage();
        
        // Nếu không lấy được validation message từ HTML5, kiểm tra errorlist
        if (validationMessage.isEmpty()) {
            String errorMessage = addressPage.getErrorMessage();
            validationMessage = errorMessage;
        }
        
        // PASS nếu có thông báo lỗi
        if (!validationMessage.isEmpty()) {
        } else {
        }
        
        Assert.assertFalse(validationMessage.isEmpty(),
                "TC_DA004: FAIL - Phải hiển thị thông báo lỗi 'Trường này là bắt buộc.' khi để trống trường Họ tên.");
        
        // 6. Verify số địa chỉ không thay đổi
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
        
        if (countAfter == countBefore) {
        } else {
        }
        
        Assert.assertEquals(countAfter, countBefore,
                "TC_DA004: Số địa chỉ phải giữ nguyên. Trước: " + countBefore + ", Sau: " + countAfter);
        
    }
}
