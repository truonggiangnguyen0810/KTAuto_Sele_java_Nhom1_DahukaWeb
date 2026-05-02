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
 * ProductDetailPage — trang chi tiet san pham (/product/<slug>/).
 *
 * Locators tu view_product_detail.html:
 *   - h1.product-display-name → ten san pham (dòng 26)
 *   - p.product-sku-label → ma SKU (dòng 27) — LUU Y: trang chi tiet KHONG hien thi gia
 *   - button.btn-buy-now → nut "Mua ngay" (dòng 50)
 *   - button.btn-add-cart → nut "Them vao gio hang" (dòng 55)
 *   - .tab-btn-minimal → cac tab: Thong so, Tinh nang, Mo ta chi tiet (dòng 82-84)
 *   - .thumb-box → thumbnail anh (dòng 68, 72)
 *   - #mainImg → anh chinh (dòng 65)
 *   - .page-breadcrumbs → breadcrumb (dòng 16)
 *   - .specs-grid .spec-label / .spec-value → bang thong so ky thuat (dòng 93-104)
 */
public class ProductDetailPage extends GeneralPage {

    // ----------------------------------------------------------------
    // Locators
    // ----------------------------------------------------------------

    /** Ten san pham — <h1 class="product-display-name">{{ product.name }}</h1> */
    private final By lblProductName   = By.cssSelector("h1.product-display-name");

    /** Ma SKU — <p class="product-sku-label">Ma san pham: {{ product.sku }}</p> */
    private final By lblProductSku    = By.cssSelector("p.product-sku-label");

    /** Nut "Mua ngay" — <button type="submit" class="btn-buy-now">Mua ngay</button> */
    private final By btnBuyNow        = By.cssSelector("button.btn-buy-now");

    /** Nut "Them vao gio hang" — <button type="submit" class="btn-add-cart"> */
    private final By btnAddToCart     = By.cssSelector("button.btn-add-cart");

    /** Tab buttons — <button class="tab-btn-minimal">Thong so</button> */
    private final By tabButtons       = By.cssSelector(".tab-btn-minimal");

    /** Breadcrumb — <nav class="page-breadcrumbs"> */
    private final By breadcrumb       = By.cssSelector(".page-breadcrumbs");

    /** Anh chinh — <img id="mainImg"> */
    private final By mainImage        = By.id("mainImg");

    /** Thumbnail anh — <div class="thumb-box"> */
    private final By thumbItems       = By.cssSelector(".thumb-box");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mo trang chi tiet san pham theo ID. */
    public void openById(String productId) {
        DriverManager.getDriver().get(Constant.BASE_URL + "product/" + productId + "/");
    }

    // ----------------------------------------------------------------
    // Actions
    // ----------------------------------------------------------------

    /** Click nut "Mua ngay". */
    public CartPage clickBuyNow() {
        DriverManager.getDriver().findElement(btnBuyNow).click();
        return new CartPage();
    }


    /** Click nut "Them vao gio hang". */
    public CartPage clickAddToCart() {
        DriverManager.getDriver().findElement(btnAddToCart).click();
        return new CartPage();
    }

    /** Click tab theo ten (Thong so / Tinh nang / Mo ta chi tiet). */
    public void clickTab(String tabName) {
        List<WebElement> tabs = DriverManager.getDriver().findElements(tabButtons);
        for (WebElement tab : tabs) {
            if (tab.getText().trim().equalsIgnoreCase(tabName)) {
                tab.click();
                break;
            }
        }
    }

    /** Kiem tra tab content theo id co class "active" hay khong. */
    public boolean isTabContentActive(String tabId) {
        WebElement el = DriverManager.getDriver().findElement(By.id(tabId));
        String classes = el.getAttribute("class");
        return classes != null && classes.contains("active");
    }

    /** Click thumbnail anh theo index. */
    public void clickThumbnail(int index) {
        List<WebElement> thumbs = DriverManager.getDriver().findElements(thumbItems);
        if (index < thumbs.size()) {
            thumbs.get(index).click();
        }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    /** Lay ten san pham tu h1.product-display-name. */
    public String getProductName() {
        return DriverManager.getDriver().findElement(lblProductName).getText().trim();
    }

    /** Lay ma SKU tu p.product-sku-label. */
    public String getProductSku() {
        return DriverManager.getDriver().findElement(lblProductSku).getText().trim();
    }

    /**
     * Lay gia san pham — LUU Y: trang chi tiet KHONG hien thi gia.
     * Method nay giu lai de khong voi code cu, nhung se tra ve "".
     * De lay gia, dung CatalogPage.getProductPrice() hoac getProductPriceValue().
     */
    public String getProductPrice() {
        return "";
    }

    /** Lay text breadcrumb. */
    public String getBreadcrumbText() {
        return DriverManager.getDriver().findElement(breadcrumb).getText().trim();
    }

    /** Lay text muc cuoi cung cua breadcrumb (the <b>). */
    public String getBreadcrumbCurrentText() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (String) js.executeScript(
                "var b = document.querySelector('.page-breadcrumbs b');" +
                "return b ? b.textContent.trim() : '';");
    }

    /** Lay text muc giua cua breadcrumb (the <a> thu 2 - category). */
    public String getBreadcrumbCategoryText() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (String) js.executeScript(
                "var links = document.querySelectorAll('.page-breadcrumbs a');" +
                "return links.length >= 2 ? links[1].textContent.trim() : '';");
    }

    /** Lay mo ta ngan (.product-highlights-list). */
    public String getShortDescription() {
        try {
            return DriverManager.getDriver()
                    .findElement(By.cssSelector(".product-highlights-list")).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lay src anh chinh. */
    public String getMainImageSrc() {
        return DriverManager.getDriver().findElement(mainImage).getAttribute("src");
    }

    /** Lay src cua thumbnail theo index. */
    public String getThumbnailSrc(int index) {
        List<WebElement> thumbs = DriverManager.getDriver().findElements(thumbItems);
        if (index < thumbs.size()) {
            return thumbs.get(index).findElement(By.tagName("img")).getAttribute("src");
        }
        return "";
    }

    /** Dem so thumbnail. */
    public int getThumbnailCount() {
        return DriverManager.getDriver().findElements(thumbItems).size();
    }

    /** Lay thong bao toast hien tai. */
    public String getToastMessage() {
        try {
            WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(3));
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".site-toast:not(.hide) span")));
            return DriverManager.getDriver()
                    .findElement(By.cssSelector(".site-toast:not(.hide) span")).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiem tra dang o trang chi tiet san pham. */
    public boolean isOnProductDetailPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/product/");
    }

    /** Lay URL hien tai. */
    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    // ----------------------------------------------------------------
    // Spec Getters — Lay thong so ky thuat tu bang specs-grid
    // ----------------------------------------------------------------

    /**
     * Lay so loi loc cua san pham tu trang chi tiet.
     * Cau truc HTML: div.specs-grid chua cac cap spec-label + spec-value lien tiep.
     * Tim spec-label co text "So loi loc" → lay spec-value tai cung vi tri index.
     * Vi du: <div class="spec-label">So loi loc</div><div class="spec-value">10 loi loc</div>
     * @return gia tri spec-value (VD: "10 loi loc"), hoac "" neu khong tim thay.
     */
    public String getSpecFiltersCount() {
        return getSpecValueByLabel("Số lõi lọc");
    }

    /**
     * Lay gia tri spec bat ky theo ten label.
     * Dung JavascriptExecutor lay textContent truc tiep tu DOM, bypass van de Selenium getText().
     * HTML: <div class="spec-label">Số lõi lọc</div><div class="spec-value">9</div>
     * @param label ten thong so (VD: "So loi loc", "Cong suat loc", "Bao hanh")
     * @return gia tri spec-value, hoac "" neu khong tim thay.
     */
    public String getSpecValueByLabel(String label) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector(".specs-grid .spec-label")));
        } catch (Exception e) {
            return "";
        }
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        String script =
                "var labels = document.querySelectorAll('.specs-grid .spec-label');" +
                "var values = document.querySelectorAll('.specs-grid .spec-value');" +
                "for (var i = 0; i < labels.length; i++) {" +
                "  if (labels[i].textContent.trim() === arguments[0]) {" +
                "    return values[i] ? values[i].textContent.trim() : '';" +
                "  }" +
                "}" +
                "return '';";
        return (String) js.executeScript(script, label);
    }

    /** Lay danh sach tat ca spec-label trong .specs-grid. */
    public List<String> getAllSpecLabels() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (List<String>) js.executeScript(
                "var labels = document.querySelectorAll('.specs-grid .spec-label');" +
                "var result = [];" +
                "for (var i = 0; i < labels.length; i++) {" +
                "  result.push(labels[i].textContent.trim());" +
                "}" +
                "return result;");
    }

    /** Lay danh sach tat ca spec-value trong .specs-grid. */
    public List<String> getAllSpecValues() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (List<String>) js.executeScript(
                "var values = document.querySelectorAll('.specs-grid .spec-value');" +
                "var result = [];" +
                "for (var i = 0; i < values.length; i++) {" +
                "  result.push(values[i].textContent.trim());" +
                "}" +
                "return result;");
    }

    // ----------------------------------------------------------------
    // Inner class ProductData — Luu thong tin SP thu thap tu catalog + detail
    // ----------------------------------------------------------------

    public static class ProductData {

        private final String name;
        private final String coreCount;
        private final int price;

        public ProductData(String name, String coreCount, int price) {
            this.name = name;
            this.coreCount = coreCount;
            this.price = price;
        }

        public String getName() {
            return name;
        }

        public String getCoreCount() {
            return coreCount;
        }

        public int getPrice() {
            return price;
        }

        public int getCoreNumber() {
            if (coreCount == null || coreCount.isEmpty()) return 0;
            String num = coreCount.replaceAll("[^0-9]", "").trim();
            if (num.isEmpty()) return 0;
            return Integer.parseInt(num);
        }

        public boolean hasCore(String core) {
            if (coreCount == null || coreCount.isEmpty()) return false;
            return getCoreNumber() == Integer.parseInt(core);
        }

        public boolean isPriceInRange(int min, int max) {
            return price >= min && price <= max;
        }
    }
}
