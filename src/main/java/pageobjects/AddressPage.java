package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * AddressPage — trang quản lý địa chỉ.
 *
 * URL: /account/addresses/
 * Template: addresses.html
 *
 * Cơ chế hoạt động:
 *   - Nút "Thêm địa chỉ" và "Chỉnh sửa" mở modal AJAX (#addressModal)
 *   - Form địa chỉ được load vào #addressModalBody qua AJAX
 *   - Tỉnh/Huyện/Xã dùng 3 select (id_province_select, id_district_select, id_ward_select)
 *     + 3 hidden input (id_province, id_district, id_ward) để submit
 *   - Nút "Xóa" mở modal xác nhận (#deleteAddressModal)
 *
 * Locators — Danh sách (addresses.html):
 *   - .address-item          → từng địa chỉ
 *   - .address-name          → tên người nhận
 *   - .address-default       → nhãn "Địa chỉ mặc định hiện tại"
 *   - .address-actions .btn-edit   → nút Chỉnh sửa
 *   - .address-actions .btn-delete → nút Xóa
 *   - a.address-add-card     → nút Thêm địa chỉ
 *
 * Locators — Modal form (_address_form.html):
 *   - #addressModal          → modal container
 *   - #id_phone              → Số điện thoại
 *   - #id_full_name          → Họ tên
 *   - #id_province_select    → Select Tỉnh/Thành phố
 *   - #id_district_select    → Select Quận/Huyện
 *   - #id_ward_select        → Select Phường/Xã
 *   - #id_province           → Hidden input tỉnh (giá trị text)
 *   - #id_district           → Hidden input huyện (giá trị text)
 *   - #id_ward               → Hidden input xã (giá trị text)
 *   - #id_address_detail     → Địa chỉ chi tiết
 *   - input[name='address_type'] → Radio loại địa chỉ
 *   - #id_is_default         → Checkbox mặc định
 *   - button.account-btn-outline[type='submit'] → nút Xác nhận
 *
 * Locators — Modal xóa (#deleteAddressModal):
 *   - #deleteAddressModal    → modal xác nhận xóa
 *   - #deleteAddressForm button[type='submit'] → nút Xác nhận xóa
 *   - .close-modal           → nút đóng modal
 */
public class AddressPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Danh sách
    // ----------------------------------------------------------------
    private final By lnkAddNew      = By.cssSelector("a.address-add-card");
    private final By rowAddresses   = By.cssSelector(".address-item");
    private final By lblAddressName = By.cssSelector(".address-name");
    private final By lblDefault     = By.cssSelector(".address-default");

    // ----------------------------------------------------------------
    // Locators — Modal form địa chỉ
    // ----------------------------------------------------------------
    private final By modalAddress      = By.id("addressModal");
    private final By txtPhone          = By.id("id_phone");
    private final By txtFullName       = By.id("id_full_name");
    private final By selProvince       = By.id("id_province_select");
    private final By selDistrict       = By.id("id_district_select");
    private final By selWard           = By.id("id_ward_select");
    private final By hidProvince       = By.id("id_province");
    private final By hidDistrict       = By.id("id_district");
    private final By hidWard           = By.id("id_ward");
    private final By txtAddressDetail  = By.id("id_address_detail");
    private final By rdoAddressType    = By.cssSelector("input[name='address_type']");
    private final By chkDefault        = By.id("id_is_default");
    private final By btnSubmit         = By.cssSelector("button.account-btn-outline[type='submit']");
    private final By lblErrors         = By.cssSelector(".errorlist");

    // ----------------------------------------------------------------
    // Locators — Modal xóa
    // ----------------------------------------------------------------
    private final By modalDelete       = By.id("deleteAddressModal");
    private final By btnConfirmDelete  = By.cssSelector("#deleteAddressForm button[type='submit']");
    private final By btnCloseModal     = By.cssSelector(".close-modal");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/account/addresses/");
    }

    // ----------------------------------------------------------------
    // Actions — Danh sách
    // ----------------------------------------------------------------

    /** Click nút "Thêm địa chỉ" (mở modal AJAX). */
    public void clickAddNew() {
        DriverManager.getDriver().findElement(lnkAddNew).click();
    }

    /** Click "Chỉnh sửa" địa chỉ theo index (0-based). */
    public void clickEdit(int index) {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (index < addresses.size()) {
            addresses.get(index).findElement(By.cssSelector(".btn-edit")).click();
        }
    }

    /** Click "Xóa" địa chỉ theo index (0-based) — mở modal xác nhận. */
    public void clickDelete(int index) {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (index < addresses.size()) {
            addresses.get(index).findElement(By.cssSelector(".btn-delete")).click();
        }
    }

    // ----------------------------------------------------------------
    // Actions — Modal form địa chỉ
    // ----------------------------------------------------------------

    /** Chờ modal form địa chỉ hiển thị và form được load vào. */
    public void waitForAddressModal() {
        new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(txtPhone));
    }

    /** Điền số điện thoại. */
    public void fillPhone(String phone) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(8))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtPhone));
            WebElement el = DriverManager.getDriver().findElement(txtPhone);
            el.clear();
            el.sendKeys(phone);
        } catch (Exception e) { /* ignore */ }
    }

    /** Điền họ tên. */
    public void fillFullName(String fullName) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(8))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtFullName));
            WebElement el = DriverManager.getDriver().findElement(txtFullName);
            el.clear();
            el.sendKeys(fullName);
        } catch (Exception e) { /* ignore */ }
    }

    /**
     * Chọn Tỉnh/Thành phố theo tên hiển thị.
     * Select được populate bằng AJAX từ provinces.open-api.vn — cần chờ options load.
     */
    public void selectProvince(String province) {
        try {
            // Chờ select có options (không chỉ placeholder)
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(driver -> driver.findElements(selProvince).size() > 0
                            && driver.findElement(selProvince).findElements(By.tagName("option")).size() > 1);
            org.openqa.selenium.support.ui.Select sel =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selProvince));
            sel.selectByVisibleText(province);
            sleep(1500); // Chờ load district
        } catch (Exception e) { /* ignore */ }
    }

    /**
     * Chọn Quận/Huyện theo tên hiển thị.
     * Cần chờ sau khi chọn tỉnh.
     */
    public void selectDistrict(String district) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(driver -> {
                        WebElement sel = driver.findElement(selDistrict);
                        return !sel.getAttribute("disabled").equals("true")
                                && sel.findElements(By.tagName("option")).size() > 1;
                    });
            org.openqa.selenium.support.ui.Select sel =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selDistrict));
            sel.selectByVisibleText(district);
            sleep(1500); // Chờ load ward
        } catch (Exception e) { /* ignore */ }
    }

    /**
     * Chọn Phường/Xã theo tên hiển thị.
     * Cần chờ sau khi chọn huyện.
     */
    public void selectWard(String ward) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(driver -> {
                        WebElement sel = driver.findElement(selWard);
                        return !sel.getAttribute("disabled").equals("true")
                                && sel.findElements(By.tagName("option")).size() > 1;
                    });
            org.openqa.selenium.support.ui.Select sel =
                    new org.openqa.selenium.support.ui.Select(
                            DriverManager.getDriver().findElement(selWard));
            sel.selectByVisibleText(ward);
            sleep(500);
        } catch (Exception e) { /* ignore */ }
    }

    /** Điền địa chỉ chi tiết. */
    public void fillAddressDetail(String addressDetail) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtAddressDetail));
            WebElement el = DriverManager.getDriver().findElement(txtAddressDetail);
            el.clear();
            el.sendKeys(addressDetail);
        } catch (Exception e) { /* ignore */ }
    }

    /** Tích checkbox "Đặt địa chỉ mặc định". */
    public void checkDefaultAddress() {
        try {
            WebElement chk = DriverManager.getDriver().findElement(chkDefault);
            if (!chk.isSelected()) chk.click();
        } catch (Exception e) { /* ignore */ }
    }

    /** Click nút Submit (Xác nhận) trong form. */
    public void clickSubmit() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(btnSubmit));
            DriverManager.getDriver().findElement(btnSubmit).click();
        } catch (Exception e) { /* ignore */ }
    }

    /** Điền đầy đủ form và submit. */
    public void fillAndSubmit(String phone, String fullName, String province,
                               String district, String ward, String addressDetail) {
        fillPhone(phone);
        fillFullName(fullName);
        selectProvince(province);
        selectDistrict(district);
        selectWard(ward);
        fillAddressDetail(addressDetail);
        clickSubmit();
    }

    // ----------------------------------------------------------------
    // Actions — Modal xóa
    // ----------------------------------------------------------------

    /** Xác nhận xóa địa chỉ trong modal. */
    public void confirmDelete() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(btnConfirmDelete));
            DriverManager.getDriver().findElement(btnConfirmDelete).click();
        } catch (Exception e) { /* ignore */ }
    }

    /** Đóng modal xóa (hủy). */
    public void cancelDelete() {
        try {
            DriverManager.getDriver().findElement(btnCloseModal).click();
        } catch (Exception e) { /* ignore */ }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public int getAddressCount() {
        return DriverManager.getDriver().findElements(rowAddresses).size();
    }

    public String getFirstAddressName() {
        List<WebElement> names = DriverManager.getDriver().findElements(lblAddressName);
        return names.isEmpty() ? "" : names.get(0).getText().trim();
    }

    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            return DriverManager.getDriver().findElement(lblErrors).getText().trim();
        } catch (Exception e) { return ""; }
    }

    /** Lấy validation message HTML5 của field phone. */
    public String getPhoneValidationMessage() {
        try {
            WebElement el = DriverManager.getDriver().findElement(txtPhone);
            String msg = (String) ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", el);
            return msg != null ? msg.trim() : "";
        } catch (Exception e) { return ""; }
    }

    /** Lấy validation message HTML5 của field province select. */
    public String getProvinceValidationMessage() {
        try {
            WebElement el = DriverManager.getDriver().findElement(selProvince);
            String msg = (String) ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", el);
            return msg != null ? msg.trim() : "";
        } catch (Exception e) { return ""; }
    }

    /** Lấy validation message HTML5 của field address_detail. */
    public String getAddressDetailValidationMessage() {
        try {
            WebElement el = DriverManager.getDriver().findElement(txtAddressDetail);
            String msg = (String) ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", el);
            return msg != null ? msg.trim() : "";
        } catch (Exception e) { return ""; }
    }

    /** Kiểm tra có hiển thị thông tin địa chỉ đầy đủ không. */
    public boolean hasAddressInformation() {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (addresses.isEmpty()) return false;
        String text = addresses.get(0).getText();
        return !text.trim().isEmpty() && text.length() > 10;
    }

    public boolean hasAddNewButton() {
        return !DriverManager.getDriver().findElements(lnkAddNew).isEmpty();
    }

    public boolean hasEditButton() {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (addresses.isEmpty()) return false;
        return !addresses.get(0).findElements(By.cssSelector(".btn-edit")).isEmpty();
    }

    public boolean hasDefaultAddressLabel() {
        return !DriverManager.getDriver().findElements(lblDefault).isEmpty();
    }

    /** Kiểm tra modal form địa chỉ đang hiển thị. */
    public boolean isOnAddressFormPage() {
        try {
            WebElement modal = DriverManager.getDriver().findElement(modalAddress);
            String display = modal.getCssValue("display");
            // Modal hiển thị khi display != "none" và có form bên trong
            if ("none".equals(display)) return false;
            return !DriverManager.getDriver().findElements(txtPhone).isEmpty();
        } catch (Exception e) { return false; }
    }

    /** Kiểm tra có trường Số điện thoại trong form không. */
    public boolean hasPhoneField() {
        return !DriverManager.getDriver().findElements(txtPhone).isEmpty();
    }

    /** Kiểm tra có trường Họ tên trong form không. */
    public boolean hasFullNameField() {
        return !DriverManager.getDriver().findElements(txtFullName).isEmpty();
    }

    /** Kiểm tra có select Tỉnh/Thành phố không. */
    public boolean hasProvinceField() {
        return !DriverManager.getDriver().findElements(selProvince).isEmpty();
    }

    /** Kiểm tra có select Quận/Huyện không. */
    public boolean hasDistrictField() {
        return !DriverManager.getDriver().findElements(selDistrict).isEmpty();
    }

    /** Kiểm tra có select Phường/Xã không. */
    public boolean hasWardField() {
        return !DriverManager.getDriver().findElements(selWard).isEmpty();
    }

    /** Kiểm tra có trường Địa chỉ chi tiết không. */
    public boolean hasAddressDetailField() {
        return !DriverManager.getDriver().findElements(txtAddressDetail).isEmpty();
    }

    /** Kiểm tra có radio Loại địa chỉ không (phải có ít nhất 2). */
    public boolean hasAddressTypeField() {
        return DriverManager.getDriver().findElements(rdoAddressType).size() >= 2;
    }

    /** Kiểm tra có checkbox "Đặt địa chỉ mặc định" không. */
    public boolean hasDefaultCheckbox() {
        return !DriverManager.getDriver().findElements(chkDefault).isEmpty();
    }

    /** Kiểm tra có nút Submit không. */
    public boolean hasSubmitButton() {
        return !DriverManager.getDriver().findElements(btnSubmit).isEmpty();
    }

    /** Kiểm tra form trống (phone, fullName, addressDetail đều rỗng). */
    public boolean isFormEmpty() {
        try {
            String phone  = DriverManager.getDriver().findElement(txtPhone).getAttribute("value");
            String name   = DriverManager.getDriver().findElement(txtFullName).getAttribute("value");
            String detail = DriverManager.getDriver().findElement(txtAddressDetail).getAttribute("value");
            return phone.trim().isEmpty() && name.trim().isEmpty() && detail.trim().isEmpty();
        } catch (Exception e) { return false; }
    }

    /** Đếm số địa chỉ mặc định (có nhãn .address-default). */
    public int countDefaultAddresses() {
        return DriverManager.getDriver().findElements(lblDefault).size();
    }

    /** Lấy validation message HTML5 của field full_name. */
    public String getFullNameValidationMessage() {
        try {
            WebElement el = DriverManager.getDriver().findElement(txtFullName);
            String msg = (String) ((JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", el);
            return msg != null ? msg.trim() : "";
        } catch (Exception e) { return ""; }
    }

    /** Kiểm tra có địa chỉ với tên cụ thể không. */
    public boolean hasAddressWithName(String name) {
        for (WebElement address : DriverManager.getDriver().findElements(rowAddresses)) {
            if (address.getText().contains(name)) return true;
        }
        return false;
    }

    public boolean isOnAddressListPage() {
        String url = DriverManager.getDriver().getCurrentUrl();
        return url.contains("/account/addresses/")
                && !url.contains("/add/")
                && !url.contains("/edit/")
                && !url.contains("/delete/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
