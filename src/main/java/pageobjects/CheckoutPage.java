package pageobjects;

import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * CheckoutPage — màn hình thanh toán / đặt hàng sau khi bấm "Tiến hành thanh toán".
 *
 * Class này dùng locator mềm để phù hợp với nhiều trạng thái UI khác nhau:
 * - bước checkout orderScreen trong cart
 * - màn thanh toán có chọn phương thức chuyển khoản / tiền mặt
 * - phần tiền cọc / QR / xác nhận thanh toán
 */
public class CheckoutPage extends GeneralPage {

    private final By checkoutRoot = By.cssSelector("#orderScreen, .checkout, .checkout-screen, .payment-screen, .payment-step, .payment-form");
    private final By transferOption = By.xpath("//*[self::label or self::button or self::div or self::span][contains(normalize-space(),'Chuyển khoản') or contains(normalize-space(),'Chuyen khoan') or contains(normalize-space(),'Transfer')]");
    private final By cashOption = By.xpath("//*[self::label or self::button or self::div or self::span][contains(normalize-space(),'Tiền mặt') or contains(normalize-space(),'Tien mat') or contains(normalize-space(),'Cash')]");
    private final By depositPercent = By.id("depositPercentValue");
    private final By depositAmount = By.id("depositAmountText");
    private final By depositPlus = By.cssSelector("button.deposit-stepper-btn[data-delta='5']");
    private final By depositMinus = By.cssSelector("button.deposit-stepper-btn[data-delta='-5']");
    private final By radioDepositPayment = By.cssSelector("input[name='cart_payment_type'][value='deposit']");
    private final By qrImage = By.cssSelector("img[src*='qr'], img[alt*='qr'], .qr-code img, .payment-qr img, .qr-container img");
    private final By confirmPaymentButton = By.xpath("//button[contains(normalize-space(),'XÁC NHẬN') or contains(normalize-space(),'Xác nhận') or contains(normalize-space(),'CHUYỂN KHOẢN') or contains(normalize-space(),'ĐẶT HÀNG')]");
    private final By successMessage = By.xpath("//*[contains(normalize-space(),'Success') or contains(normalize-space(),'Thành công') or contains(normalize-space(),'Thanh cong')]");
    private final By payButtonDisabled = By.xpath("//button[contains(normalize-space(),'Thanh toán') or contains(normalize-space(),'Thanh toan')]");
    private final By requiredDepositNotice = By.xpath("//*[contains(normalize-space(),'yêu cầu chuyển khoản trước số tiền cọc') or contains(normalize-space(),'yeu cau chuyen khoan truoc so tien coc') or contains(normalize-space(),'tiền cọc')]");

    /** Đợi checkout load xong. */
    public void waitForCheckout() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
                    .until(driver -> !driver.findElements(checkoutRoot).isEmpty()
                            || !driver.findElements(transferOption).isEmpty()
                            || !driver.findElements(cashOption).isEmpty());
        } catch (Exception ignored) {
        }
    }

    /** Kiểm tra đang ở màn thanh toán. */
    public boolean isOnCheckoutPage() {
        return !DriverManager.getDriver().findElements(checkoutRoot).isEmpty()
                || DriverManager.getDriver().getCurrentUrl().contains("checkout")
                || DriverManager.getDriver().getCurrentUrl().contains("payment");
    }

    /** Chọn phương thức chuyển khoản. */
    public void selectTransfer() {
        clickFirstPresent(transferOption);
    }

    /** Chọn phương thức tiền mặt. */
    public void selectCash() {
        clickFirstPresent(cashOption);
    }

    /** Chọn phương thức thanh toán cọc. */
    public void selectDepositPayment() {
        try {
            WebElement radio = DriverManager.getDriver().findElement(radioDepositPayment);
            if (!radio.isSelected()) {
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].click();", radio);
                sleep(500);
            }
        } catch (Exception ignored) {
        }
    }

    /** Tăng tiền cọc theo step hiện có. */
    public void increaseDeposit() {
        clickFirstPresent(depositPlus);
    }

    /** Giảm tiền cọc theo step hiện có. */
    public void decreaseDeposit() {
        clickFirstPresent(depositMinus);
    }

    /** Lấy text % tiền cọc nếu có. */
    public String getDepositPercentText() {
        return readText(depositPercent);
    }

    /** Lấy % tiền cọc dưới dạng số. */
    public int getDepositPercentAsInt() {
        String percent = getDepositPercentText();
        try {
            return Integer.parseInt(percent.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    /** Lấy text số tiền cọc nếu có. */
    public String getDepositAmountText() {
        return readText(depositAmount);
    }

    /** Lấy số tiền cọc (alias cho getDepositAmountText). */
    public String getDepositAmount() {
        return getDepositAmountText();
    }

    /** Kiểm tra QR có hiển thị hay không. */
    public boolean isQrVisible() {
        return !DriverManager.getDriver().findElements(qrImage).isEmpty();
    }

    /** Lấy font-weight của lựa chọn tiền mặt (dùng cho kiểm tra UI in đậm). */
    public String getCashOptionFontWeight() {
        return readCssValue(cashOption, "font-weight");
    }

    /** Kiểm tra lựa chọn tiền mặt có đang in đậm không. */
    public boolean isCashOptionBold() {
        String weight = getCashOptionFontWeight();
        return "bold".equalsIgnoreCase(weight)
                || (!weight.isEmpty() && Integer.parseInt(weight.replaceAll("[^0-9]", "")) >= 600);
    }

    /** Kiểm tra nút thanh toán có bị disable không. */
    public boolean isPayButtonDisabled() {
        List<WebElement> buttons = DriverManager.getDriver().findElements(payButtonDisabled);
        if (buttons.isEmpty()) {
            return false;
        }
        WebElement button = buttons.get(0);
        return !button.isEnabled() || "true".equalsIgnoreCase(button.getAttribute("disabled"))
                || "true".equalsIgnoreCase(button.getAttribute("aria-disabled"));
    }

    /** Hiển thị thông báo yêu cầu cọc/chuyển khoản trước. */
    public boolean hasRequiredDepositNotice() {
        return !DriverManager.getDriver().findElements(requiredDepositNotice).isEmpty();
    }

    /** Bấm nút xác nhận thanh toán. */
    public void confirmPayment() {
        clickFirstPresent(confirmPaymentButton);
    }

    /** Đợi tới khi hiển thị trạng thái thành công. */
    public boolean waitForSuccess() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.or(
                            ExpectedConditions.visibilityOfElementLocated(successMessage),
                            ExpectedConditions.urlContains("success"),
                            ExpectedConditions.urlContains("orders")
                    ));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Kiểm tra có hiển thị thông báo thành công hay không. */
    public boolean isSuccessVisible() {
        return !DriverManager.getDriver().findElements(successMessage).isEmpty();
    }

    /** Lấy URL hiện tại. */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    /** Click nút "Thay đổi" để mở popup thêm/sửa địa chỉ. */
    public void clickChangeAddress() {
        By changeAddressButton = By.xpath("//button[contains(normalize-space(),'Thay đổi') or contains(normalize-space(),'THAY ĐỔI') or contains(normalize-space(),'Change')]");
        clickFirstPresent(changeAddressButton);
        sleep(1000);
    }

    /** Điền form địa chỉ trong popup checkout. */
    public void fillAddressInPopup(String phone, String fullName, String addressDetail) {
        try {
            // Điền số điện thoại
            By phoneInput = By.cssSelector("input[placeholder*='điện thoại'], input[placeholder*='phone'], input[name*='phone']");
            List<WebElement> phoneElements = DriverManager.getDriver().findElements(phoneInput);
            if (!phoneElements.isEmpty()) {
                phoneElements.get(0).clear();
                phoneElements.get(0).sendKeys(phone);
                sleep(500);
            }

            // Điền họ tên
            By fullNameInput = By.cssSelector("input[placeholder*='tên'], input[placeholder*='name'], input[name*='name']");
            List<WebElement> nameElements = DriverManager.getDriver().findElements(fullNameInput);
            if (!nameElements.isEmpty()) {
                nameElements.get(0).clear();
                nameElements.get(0).sendKeys(fullName);
                sleep(500);
            }

            // Dropdown tỉnh/thành phố - tự động chọn option đầu tiên (không phải option rỗng)
            try {
                WebElement provinceSelect = DriverManager.getDriver().findElement(
                    By.cssSelector("select[name*='province'], select[name*='tinh'], .province-select select"));
                org.openqa.selenium.support.ui.Select provinceDropdown = 
                    new org.openqa.selenium.support.ui.Select(provinceSelect);
                if (provinceDropdown.getOptions().size() > 1) {
                    provinceDropdown.selectByIndex(1); // Chọn option thứ 2 (bỏ qua option rỗng)
                    sleep(1500);
                }
            } catch (Exception e) {
                System.out.println("Không tìm thấy dropdown tỉnh/thành phố");
            }

            // Dropdown quận/huyện - tự động chọn option đầu tiên
            try {
                WebElement districtSelect = DriverManager.getDriver().findElement(
                    By.cssSelector("select[name*='district'], select[name*='quan'], .district-select select"));
                org.openqa.selenium.support.ui.Select districtDropdown = 
                    new org.openqa.selenium.support.ui.Select(districtSelect);
                if (districtDropdown.getOptions().size() > 1) {
                    districtDropdown.selectByIndex(1);
                    sleep(1500);
                }
            } catch (Exception e) {
                System.out.println("Không tìm thấy dropdown quận/huyện");
            }

            // Dropdown phường/xã - tự động chọn option đầu tiên
            try {
                WebElement wardSelect = DriverManager.getDriver().findElement(
                    By.cssSelector("select[name*='ward'], select[name*='phuong'], .ward-select select"));
                org.openqa.selenium.support.ui.Select wardDropdown = 
                    new org.openqa.selenium.support.ui.Select(wardSelect);
                if (wardDropdown.getOptions().size() > 1) {
                    wardDropdown.selectByIndex(1);
                    sleep(1500);
                }
            } catch (Exception e) {
                System.out.println("Không tìm thấy dropdown phường/xã");
            }

            // Điền địa chỉ chi tiết
            By addressInput = By.cssSelector("textarea[placeholder*='địa chỉ'], textarea[placeholder*='address'], textarea[name*='address'], input[placeholder*='địa chỉ']");
            List<WebElement> addressElements = DriverManager.getDriver().findElements(addressInput);
            if (!addressElements.isEmpty()) {
                addressElements.get(0).clear();
                addressElements.get(0).sendKeys(addressDetail);
                sleep(500);
            }

        } catch (Exception e) {
            System.out.println("Error filling address form: " + e.getMessage());
        }
    }

    /** Click nút "Xác nhận" trong popup địa chỉ. */
    public void clickConfirmAddressPopup() {
        By confirmButton = By.xpath("//button[contains(normalize-space(),'XÁC NHẬN') or contains(normalize-space(),'Xác nhận') or contains(normalize-space(),'Confirm')]");
        clickFirstPresent(confirmButton);
        sleep(2000);
    }

    private void clickFirstPresent(By locator) {
        List<WebElement> elements = DriverManager.getDriver().findElements(locator);
        if (!elements.isEmpty()) {
            elements.get(0).click();
        }
    }

    private String readText(By locator) {
        try {
            List<WebElement> elements = DriverManager.getDriver().findElements(locator);
            return elements.isEmpty() ? "" : elements.get(0).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    private String readCssValue(By locator, String property) {
        try {
            List<WebElement> elements = DriverManager.getDriver().findElements(locator);
            return elements.isEmpty() ? "" : elements.get(0).getCssValue(property).trim();
        } catch (Exception e) {
            return "";
        }
    }
}

