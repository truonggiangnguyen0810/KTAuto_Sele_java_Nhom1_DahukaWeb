package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * ProductDetailPage — trang chi tiết sản phẩm (/product/<id>/).
 *
 * Locators từ view_product_detail.html:
 *   - .detail-info h1 → tên sản phẩm
 *   - .detail-info p (font-size:28px) → giá sản phẩm
 *   - button.account-btn-dark → nút "MUA NGAY"
 *   - button.account-btn-outline (có fa-shopping-cart) → nút "THÊM GIỎ HÀNG"
 *   - .tab-btn → các tab (Thông số, Tính năng, Mô tả)
 *   - .page-breadcrumbs → breadcrumb
 */
public class ProductDetailPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------
    private final By lblProductName   = By.cssSelector(".detail-info h1");
    private final By lblProductPrice  = By.cssSelector(".detail-info p");
    private final By btnBuyNow        = By.xpath("//button[contains(@class,'account-btn-dark') and contains(text(),'MUA NGAY')]");
    private final By btnAddToCart     = By.xpath("//button[contains(@class,'account-btn-outline') and contains(text(),'THÊM GIỎ HÀNG')]");
    private final By tabButtons       = By.cssSelector(".tab-btn");
    private final By breadcrumb       = By.cssSelector(".page-breadcrumbs");
    private final By mainImage        = By.id("mainImg");
    private final By thumbItems       = By.cssSelector(".thumb-item");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang chi tiết sản phẩm theo ID. */
    public void openById(String productId) {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/product/" + productId + "/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Click nút "MUA NGAY". */
    public CartPage clickBuyNow() {
        DriverManager.getDriver().findElement(btnBuyNow).click();
        return new CartPage();
    }

    /** Click nút "THÊM GIỎ HÀNG". */
    public CartPage clickAddToCart() {
        DriverManager.getDriver().findElement(btnAddToCart).click();
        return new CartPage();
    }

    /** Click tab theo tên (Thông số / Tính năng / Mô tả chi tiết). */
    public void clickTab(String tabName) {
        List<WebElement> tabs = DriverManager.getDriver().findElements(tabButtons);
        for (WebElement tab : tabs) {
            if (tab.getText().trim().equalsIgnoreCase(tabName)) {
                tab.click();
                break;
            }
        }
    }

    /** Click thumbnail ảnh theo index. */
    public void clickThumbnail(int index) {
        List<WebElement> thumbs = DriverManager.getDriver().findElements(thumbItems);
        if (index < thumbs.size()) {
            thumbs.get(index).click();
        }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public String getProductName() {
        return DriverManager.getDriver().findElement(lblProductName).getText().trim();
    }

    public String getProductPrice() {
        return DriverManager.getDriver().findElement(lblProductPrice).getText().trim();
    }

    public String getBreadcrumbText() {
        return DriverManager.getDriver().findElement(breadcrumb).getText().trim();
    }

    public String getMainImageSrc() {
        return DriverManager.getDriver().findElement(mainImage).getAttribute("src");
    }

    public boolean isOnProductDetailPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/product/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
