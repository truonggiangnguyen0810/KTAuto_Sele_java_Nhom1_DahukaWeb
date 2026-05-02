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
 * CatalogPage — trang danh sách sản phẩm (/catalog/).
 *
 * Locators từ view_products.html:
 *   - article.catalog-card → từng sản phẩm
 *   - .catalog-card h3 → tên sản phẩm
 *   - .catalog-price → giá sản phẩm
 *   - a.account-btn-dark → nút "Tìm hiểu thêm"
 *   - button.compare-btn → nút "So sánh"
 *   - .catalog-filters → sidebar bộ lọc
 *   - .catalog-pagination → phân trang
 *   - #compareBar → thanh so sánh sticky
 *   - #btnCompareGo → nút "So sánh ngay"
 */
public class CatalogPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By rowProducts      = By.cssSelector("article.catalog-card");
    private final By lblProductName   = By.cssSelector("article.catalog-card h3");
    private final By lblProductPrice  = By.cssSelector("article.catalog-card .catalog-price");
    private final By btnViewDetail    = By.cssSelector("article.catalog-card a.account-btn-dark");
    private final By btnCompare       = By.cssSelector("article.catalog-card button.compare-btn");
    private final By btnAddToCart     = By.cssSelector("article.catalog-card button.account-btn-outline");
    private final By compareBar       = By.id("compareBar");
    private final By btnCompareGo     = By.id("btnCompareGo");
    private final By lblCompareCount  = By.id("compareCountLabel");
    private final By paginationNext   = By.cssSelector(".catalog-pagination a:last-child");
    private final By paginationPrev   = By.cssSelector(".catalog-pagination a:first-child");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang catalog trực tiếp. */
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/catalog/");
    }

    /** Mở catalog với filter category. */
    public void openWithCategory(String categoryId) {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/catalog/?category=" + categoryId);
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Click "Tìm hiểu thêm" của sản phẩm đầu tiên. */
    public ProductDetailPage viewFirstProduct() {
        List<WebElement> products = DriverManager.getDriver().findElements(rowProducts);
        if (!products.isEmpty()) {
            products.get(0).findElement(By.cssSelector("a.account-btn-dark")).click();
        }
        return new ProductDetailPage();
    }

    /** Click nút "So sánh" của sản phẩm theo index (0-based). */
    public void addToCompare(int index) {
        List<WebElement> products = DriverManager.getDriver().findElements(rowProducts);
        if (index < products.size()) {
            products.get(index).findElement(By.cssSelector("button.compare-btn")).click();
            sleep(500);
        }
    }

    /** Click icon giỏ hàng của sản phẩm đầu tiên để thêm vào giỏ. */
    public void addFirstProductToCart() {
        List<WebElement> products = DriverManager.getDriver().findElements(rowProducts);
        if (!products.isEmpty()) {
            WebElement firstProduct = products.get(0);
            List<WebElement> cartButtons = firstProduct.findElements(btnAddToCart);
            if (!cartButtons.isEmpty()) {
                // Scroll to element truoc khi click
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].scrollIntoView({block: 'center'});", cartButtons.get(0));
                sleep(500);
                
                // Click bang JavaScript de chac chan
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].click();", cartButtons.get(0));
                
                // Doi AJAX response
                sleep(2000);
            }
        }
    }

    /** Click icon giỏ hàng của sản phẩm theo index (0-based). */
    public void addProductToCart(int index) {
        List<WebElement> products = DriverManager.getDriver().findElements(rowProducts);
        if (index < products.size()) {
            List<WebElement> cartButtons = products.get(index).findElements(btnAddToCart);
            if (!cartButtons.isEmpty()) {
                cartButtons.get(0).click();
                sleep(1000);
            }
        }
    }

    /** Click nút "So sánh ngay" trên thanh compare bar. */
    public ComparisonPage clickCompareNow() {
        DriverManager.getDriver().findElement(btnCompareGo).click();
        return new ComparisonPage();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Đếm số sản phẩm hiển thị trên trang. */
    public int getProductCount() {
        return DriverManager.getDriver().findElements(rowProducts).size();
    }

    /** Lấy tên sản phẩm đầu tiên. */
    public String getFirstProductName() {
        List<WebElement> names = DriverManager.getDriver().findElements(lblProductName);
        return names.isEmpty() ? "" : names.get(0).getText().trim();
    }

    /** Kiểm tra thanh compare bar có hiển thị không. */
    public boolean isCompareBarVisible() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(compareBar));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Lấy text đếm sản phẩm đang so sánh. */
    public String getCompareCountLabel() {
        try {
            return DriverManager.getDriver().findElement(lblCompareCount).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiểm tra đang ở trang catalog không. */
    public boolean isOnCatalogPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/catalog/");
    }

    /** Lấy URL hiện tại. */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
