package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * ComparisonPage — trang so sánh sản phẩm (/comparison/).
 *
 * Locators từ product_comparison.html:
 *   - .compare-product-header → header từng sản phẩm
 *   - .compare-product-header h3 → tên sản phẩm
 *   - .compare-product-header .catalog-price → giá
 *   - .spec-row → từng hàng thông số
 *   - .spec-name → tên thông số
 *   - .spec-value → giá trị thông số
 *   - a.account-btn-outline → nút "Tiếp tục xem sản phẩm"
 */
public class ComparisonPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By rowProductHeaders = By.cssSelector(".compare-product-header");
    private final By lblProductNames   = By.cssSelector(".compare-product-header h3");
    private final By rowSpecRows       = By.cssSelector("tr.spec-row");
    private final By lblSpecNames      = By.cssSelector("td.spec-name");
    private final By btnContinue       = By.cssSelector("a.account-btn-outline");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang so sánh trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/comparison/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Click nút "Tiếp tục xem sản phẩm". */
    public CatalogPage clickContinueShopping() {
        DriverManager.getDriver().findElement(btnContinue).click();
        return new CatalogPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số sản phẩm đang so sánh. */
    public int getProductCount() {
        return DriverManager.getDriver().findElements(rowProductHeaders).size();
    }

    /** Lấy tên sản phẩm theo index (0-based). */
    public String getProductName(int index) {
        List<WebElement> names = DriverManager.getDriver().findElements(lblProductNames);
        return index < names.size() ? names.get(index).getText().trim() : "";
    }

    /** Đếm số hàng thông số. */
    public int getSpecRowCount() {
        return DriverManager.getDriver().findElements(rowSpecRows).size();
    }

    /** Kiểm tra đang ở trang so sánh không. */
    public boolean isOnComparisonPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/comparison/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
