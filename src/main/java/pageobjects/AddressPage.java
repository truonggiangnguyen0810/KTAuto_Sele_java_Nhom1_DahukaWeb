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
    private final By lnkAddNew       = By.cssSelector("a[href*='add_address'], a.address-add-card");
    private final By rowAddresses    = By.cssSelector(".address-item");
    private final By lblAddressName  = By.cssSelector(".address-name");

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

    public boolean isOnAddressListPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/account/addresses/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/add/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/edit/")
                && !DriverManager.getDriver().getCurrentUrl().contains("/delete/");
    }

    public boolean isOnAddressFormPage() {
        String url = DriverManager.getDriver().getCurrentUrl();
        return url.contains("/add/") || url.contains("/edit/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
