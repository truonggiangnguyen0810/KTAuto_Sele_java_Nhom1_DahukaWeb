package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * AddressPage — trang quản lý địa chỉ (/account/addresses/).
 *
 * Locators từ addresses.html:
 *   - a[href*='add_address'] → nút "Thêm địa chỉ"
 *   - .address-item → từng địa chỉ
 *   - .address-name → tên người nhận
 *   - .address-actions a:first-child → link "Chỉnh sửa"
 *   - .address-actions a:last-child → link "Xóa"
 *
 * Locators từ address_form.html:
 *   - #id_phone → Số điện thoại
 *   - #id_full_name → Họ tên
 *   - #id_province → Tỉnh/Thành phố
 *   - #id_district → Quận/Huyện
 *   - #id_ward → Phường/Xã
 *   - #id_address_detail → Địa chỉ chi tiết
 *   - #id_is_default → Checkbox mặc định
 *   - button.account-btn-outline[type='submit'] → nút "Xác nhận"
 *
 * Locators từ delete_address.html:
 *   - button.account-btn-outline[type='submit'] → nút "Xác nhận" xóa
 *   - a.account-btn-dark → nút "Hủy"
 */
public class AddressPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators — Danh sách địa chỉ
    // ----------------------------------------------------------------
    private final By lnkAddNew       = By.cssSelector("button.btn-add-new-address, a[href*='add_address'], a.address-add-card");
    private final By rowAddresses    = By.cssSelector(".address-item, .address-selector-item");
    private final By lblAddressName  = By.cssSelector(".address-name, .address-selector-name");

    // ----------------------------------------------------------------
    // Locators — Form thêm/sửa địa chỉ
    // ----------------------------------------------------------------
    private final By txtPhone        = By.id("id_phone");
    private final By txtFullName     = By.id("id_full_name");
    private final By txtProvince     = By.id("id_province");
    private final By txtDistrict     = By.id("id_district");
    private final By txtWard         = By.id("id_ward");
    private final By txtAddressDetail = By.id("id_address_detail");
    private final By chkDefault      = By.id("id_is_default");
    private final By btnSubmit       = By.cssSelector("button.account-btn-outline[type='submit']");
    private final By lblErrors       = By.cssSelector(".errorlist");

    // ----------------------------------------------------------------
    // Locators — Trang xác nhận xóa
    // ----------------------------------------------------------------
    private final By btnConfirmDelete = By.cssSelector("button.account-btn-outline[type='submit']");
    private final By btnCancelDelete  = By.cssSelector("a.account-btn-dark");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang danh sách địa chỉ. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/account/addresses/");
    }

    // ----------------------------------------------------------------
    // Actions — Danh sách
    // ----------------------------------------------------------------

    /** Click nút "Thêm địa chỉ". */
    public void clickAddNew() {
        DriverManager.getDriver().findElement(lnkAddNew).click();
    }

    /** Click "Chỉnh sửa" địa chỉ theo index (0-based). */
    public void clickEdit(int index) {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (index < addresses.size()) {
            addresses.get(index).findElement(By.cssSelector(".address-actions a:first-child")).click();
        }
    }

    /** Click "Xóa" địa chỉ theo index (0-based). */
    public void clickDelete(int index) {
        List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
        if (index < addresses.size()) {
            addresses.get(index).findElement(By.cssSelector(".address-actions a:last-child")).click();
        }
    }

    // ----------------------------------------------------------------
    // Actions — Form thêm/sửa
    // ----------------------------------------------------------------

    /** Điền form địa chỉ và submit. */
    public void fillAndSubmit(String phone, String fullName, String province,
                               String district, String ward, String addressDetail) {
        DriverManager.getDriver().findElement(txtPhone).clear();
        DriverManager.getDriver().findElement(txtPhone).sendKeys(phone);
        DriverManager.getDriver().findElement(txtFullName).clear();
        DriverManager.getDriver().findElement(txtFullName).sendKeys(fullName);
        DriverManager.getDriver().findElement(txtProvince).clear();
        DriverManager.getDriver().findElement(txtProvince).sendKeys(province);
        DriverManager.getDriver().findElement(txtDistrict).clear();
        DriverManager.getDriver().findElement(txtDistrict).sendKeys(district);
        DriverManager.getDriver().findElement(txtWard).clear();
        DriverManager.getDriver().findElement(txtWard).sendKeys(ward);
        DriverManager.getDriver().findElement(txtAddressDetail).clear();
        DriverManager.getDriver().findElement(txtAddressDetail).sendKeys(addressDetail);
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    /** Dien tung truong rieng biet (de test validation). */
    public void fillPhone(String phone) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtPhone));
            WebElement phoneInput = DriverManager.getDriver().findElement(txtPhone);
            phoneInput.clear();
            phoneInput.sendKeys(phone);
        } catch (Exception e) {
            System.out.println("Loi khi dien So dien thoai: " + e.getMessage());
        }
    }

    public void fillFullName(String fullName) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtFullName));
            WebElement nameInput = DriverManager.getDriver().findElement(txtFullName);
            nameInput.clear();
            if (!fullName.isEmpty()) {
                nameInput.sendKeys(fullName);
            }
        } catch (Exception e) {
            System.out.println("Loi khi dien Ho ten: " + e.getMessage());
        }
    }

    public void selectProvince(String province) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtProvince));
            WebElement provinceSelect = DriverManager.getDriver().findElement(txtProvince);
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(provinceSelect);
            select.selectByVisibleText(province);
            sleep(1000); // Doi load district
        } catch (Exception e) {
            System.out.println("Loi khi chon Tinh/Thanh pho: " + e.getMessage());
        }
    }

    public void selectDistrict(String district) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtDistrict));
            WebElement districtSelect = DriverManager.getDriver().findElement(txtDistrict);
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(districtSelect);
            select.selectByVisibleText(district);
            sleep(1000); // Doi load ward
        } catch (Exception e) {
            System.out.println("Loi khi chon Quan/Huyen: " + e.getMessage());
        }
    }

    public void selectWard(String ward) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtWard));
            WebElement wardSelect = DriverManager.getDriver().findElement(txtWard);
            org.openqa.selenium.support.ui.Select select = new org.openqa.selenium.support.ui.Select(wardSelect);
            select.selectByVisibleText(ward);
            sleep(500);
        } catch (Exception e) {
            System.out.println("Loi khi chon Phuong/Xa: " + e.getMessage());
        }
    }

    public void fillAddressDetail(String addressDetail) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(txtAddressDetail));
            WebElement detailInput = DriverManager.getDriver().findElement(txtAddressDetail);
            detailInput.clear();
            detailInput.sendKeys(addressDetail);
        } catch (Exception e) {
            System.out.println("Loi khi dien Dia chi chi tiet: " + e.getMessage());
        }
    }

    public void clickSubmit() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(btnSubmit));
            DriverManager.getDriver().findElement(btnSubmit).click();
        } catch (Exception e) {
            System.out.println("Loi khi click nut Xac nhan: " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Actions — Trang xác nhận xóa
    // ----------------------------------------------------------------

    /** Xác nhận xóa địa chỉ. */
    public void confirmDelete() {
        DriverManager.getDriver().findElement(btnConfirmDelete).click();
    }

    /** Hủy xóa địa chỉ. */
    public void cancelDelete() {
        DriverManager.getDriver().findElement(btnCancelDelete).click();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số địa chỉ trong danh sách. */
    public int getAddressCount() {
        return DriverManager.getDriver().findElements(rowAddresses).size();
    }

    /** Lấy tên người nhận của địa chỉ đầu tiên. */
    public String getFirstAddressName() {
        List<WebElement> names = DriverManager.getDriver().findElements(lblAddressName);
        return names.isEmpty() ? "" : names.get(0).getText().trim();
    }

    public String getErrorMessage() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(lblErrors));
            return DriverManager.getDriver().findElement(lblErrors).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiểm tra có hiển thị thông tin địa chỉ đầy đủ không (họ tên, địa chỉ, số điện thoại). */
    public boolean hasAddressInformation() {
        try {
            List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
            if (addresses.isEmpty()) {
                return false;
            }
            // Kiểm tra địa chỉ đầu tiên có hiển thị thông tin không
            WebElement firstAddress = addresses.get(0);
            String addressText = firstAddress.getText();
            // Địa chỉ phải có nội dung (họ tên, địa chỉ, số điện thoại)
            return !addressText.trim().isEmpty() && addressText.length() > 10;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có nút "Thêm địa chỉ" không. */
    public boolean hasAddNewButton() {
        try {
            return DriverManager.getDriver().findElements(lnkAddNew).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có nút "Chỉnh sửa" không. */
    public boolean hasEditButton() {
        try {
            List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
            if (addresses.isEmpty()) {
                return false;
            }
            // Kiểm tra địa chỉ đầu tiên có nút chỉnh sửa không
            WebElement firstAddress = addresses.get(0);
            List<WebElement> editButtons = firstAddress.findElements(By.cssSelector(".address-actions a:first-child, a[href*='edit']"));
            return editButtons.size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có nhãn "Địa chỉ mặc định" không. */
    public boolean hasDefaultAddressLabel() {
        try {
            // Tìm nhãn "Địa chỉ mặc định hiện tại" hoặc "default"
            List<WebElement> defaultLabels = DriverManager.getDriver().findElements(
                    By.cssSelector(".address-default, .default-badge, span:contains('mặc định'), span:contains('Mặc định')")
            );
            if (defaultLabels.size() > 0) {
                return true;
            }
            // Kiểm tra trong text của các địa chỉ
            List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
            for (WebElement address : addresses) {
                String text = address.getText().toLowerCase();
                if (text.contains("mặc định") || text.contains("default")) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /** Tích checkbox "Đặt địa chỉ mặc định". */
    public void checkDefaultAddress() {
        try {
            WebElement checkbox = DriverManager.getDriver().findElement(chkDefault);
            if (!checkbox.isSelected()) {
                checkbox.click();
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tích checkbox mặc định: " + e.getMessage());
        }
    }

    /** Kiểm tra có địa chỉ với tên cụ thể không. */
    public boolean hasAddressWithName(String name) {
        try {
            List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
            for (WebElement address : addresses) {
                String text = address.getText();
                if (text.contains(name)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    /** Đếm số lượng địa chỉ mặc định. */
    public int countDefaultAddresses() {
        try {
            int count = 0;
            List<WebElement> addresses = DriverManager.getDriver().findElements(rowAddresses);
            for (WebElement address : addresses) {
                String text = address.getText().toLowerCase();
                if (text.contains("mặc định") || text.contains("default")) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            return 0;
        }
    }

    /** Lay validation message cua truong Ho ten (HTML5 validation). */
    public String getFullNameValidationMessage() {
        try {
            WebElement fullNameInput = DriverManager.getDriver().findElement(txtFullName);
            // Lay validation message tu HTML5 (neu co)
            String validationMsg = (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", fullNameInput);
            return validationMsg != null ? validationMsg.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Lay validation message cua truong So dien thoai (HTML5 validation). */
    public String getPhoneValidationMessage() {
        try {
            WebElement phoneInput = DriverManager.getDriver().findElement(txtPhone);
            // Lay validation message tu HTML5 (neu co)
            String validationMsg = (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", phoneInput);
            return validationMsg != null ? validationMsg.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Lay validation message cua truong Tinh/Thanh pho (HTML5 validation). */
    public String getProvinceValidationMessage() {
        try {
            WebElement provinceInput = DriverManager.getDriver().findElement(txtProvince);
            // Lay validation message tu HTML5 (neu co)
            String validationMsg = (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", provinceInput);
            return validationMsg != null ? validationMsg.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    /** Lay validation message cua truong Dia chi chi tiet (HTML5 validation). */
    public String getAddressDetailValidationMessage() {
        try {
            WebElement addressDetailInput = DriverManager.getDriver().findElement(txtAddressDetail);
            // Lay validation message tu HTML5 (neu co)
            String validationMsg = (String) ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("return arguments[0].validationMessage;", addressDetailInput);
            return validationMsg != null ? validationMsg.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isOnAddressListPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/addresses/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/add/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/edit/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/delete/");
    }

    public boolean isOnAddressFormPage() {
        String url = DriverManager.getDriver().getCurrentUrl();
        // Kiểm tra URL có chứa /add/ hoặc /edit/ (cho trang riêng)
        if (url.contains("/add/") || url.contains("/edit/")) {
            return true;
        }
        
        // Kiểm tra modal có hiển thị không
        try {
            // Kiểm tra modal addressModal (trang addresses.html)
            List<WebElement> addressModals = DriverManager.getDriver().findElements(By.id("addressModal"));
            if (!addressModals.isEmpty()) {
                WebElement modal = addressModals.get(0);
                String displayStyle = modal.getCssValue("display");
                if (!"none".equals(displayStyle)) {
                    return true;
                }
            }
            
            // Kiểm tra modal addressFormView (trang checkout.html)
            List<WebElement> formViews = DriverManager.getDriver().findElements(By.id("addressFormView"));
            if (!formViews.isEmpty()) {
                WebElement formView = formViews.get(0);
                String displayStyle = formView.getCssValue("display");
                if (!"none".equals(displayStyle)) {
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    // ----------------------------------------------------------------
    // Form Field Checkers - Kiểm tra sự tồn tại của các trường
    // ----------------------------------------------------------------

    /** Kiểm tra có trường Số điện thoại không. */
    public boolean hasPhoneField() {
        try {
            return DriverManager.getDriver().findElements(txtPhone).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Họ tên không. */
    public boolean hasFullNameField() {
        try {
            return DriverManager.getDriver().findElements(txtFullName).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Tỉnh/Thành phố không. */
    public boolean hasProvinceField() {
        try {
            // Kiểm tra cả select và hidden input
            return DriverManager.getDriver().findElements(By.id("id_province_select")).size() > 0
                    || DriverManager.getDriver().findElements(txtProvince).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Quận/Huyện không. */
    public boolean hasDistrictField() {
        try {
            // Kiểm tra cả select và hidden input
            return DriverManager.getDriver().findElements(By.id("id_district_select")).size() > 0
                    || DriverManager.getDriver().findElements(txtDistrict).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Phường/Xã không. */
    public boolean hasWardField() {
        try {
            // Kiểm tra cả select và hidden input
            return DriverManager.getDriver().findElements(By.id("id_ward_select")).size() > 0
                    || DriverManager.getDriver().findElements(txtWard).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Địa chỉ chi tiết không. */
    public boolean hasAddressDetailField() {
        try {
            return DriverManager.getDriver().findElements(txtAddressDetail).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có trường Loại địa chỉ (radio buttons) không. */
    public boolean hasAddressTypeField() {
        try {
            List<WebElement> radioButtons = DriverManager.getDriver().findElements(
                    By.cssSelector("input[type='radio'][name='address_type']")
            );
            return radioButtons.size() >= 2; // Phải có ít nhất 2 radio buttons
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có checkbox "Đặt địa chỉ mặc định" không. */
    public boolean hasDefaultCheckbox() {
        try {
            return DriverManager.getDriver().findElements(chkDefault).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có nút Submit không. */
    public boolean hasSubmitButton() {
        try {
            return DriverManager.getDriver().findElements(btnSubmit).size() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra form có trống không (các trường input không có giá trị). */
    public boolean isFormEmpty() {
        try {
            // Kiểm tra trường Số điện thoại
            WebElement phoneInput = DriverManager.getDriver().findElement(txtPhone);
            if (!phoneInput.getAttribute("value").trim().isEmpty()) {
                return false;
            }
            
            // Kiểm tra trường Họ tên
            WebElement fullNameInput = DriverManager.getDriver().findElement(txtFullName);
            if (!fullNameInput.getAttribute("value").trim().isEmpty()) {
                return false;
            }
            
            // Kiểm tra trường Địa chỉ chi tiết
            WebElement addressDetailInput = DriverManager.getDriver().findElement(txtAddressDetail);
            if (!addressDetailInput.getAttribute("value").trim().isEmpty()) {
                return false;
            }
            
            // Kiểm tra hidden fields của province, district, ward
            WebElement provinceHidden = DriverManager.getDriver().findElement(txtProvince);
            if (!provinceHidden.getAttribute("value").trim().isEmpty()) {
                return false;
            }
            
            return true; // Form trống
        } catch (Exception e) {
            return false;
        }
    }
}
