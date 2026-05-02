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
    private final By compareItemsList = By.id("compareItemsList");
    private final By btnClearAll      = By.id("btnClearAll");
    private final By toastWrap        = By.id("siteToastWrap");
    private final By toastMessage     = By.cssSelector(".site-toast:not(.hide) span");
    private final By paginationNext   = By.cssSelector(".catalog-pagination a:last-child");
    private final By paginationPrev   = By.cssSelector(".catalog-pagination a:first-child");

    // Breadcrumb locators — đường dẫn điều hướng trang
    private final By breadcrumbHome    = By.cssSelector("nav.page-breadcrumbs a");
    private final By breadcrumbCurrent = By.cssSelector("nav.page-breadcrumbs b");

    // Filter locators — sidebar bên trái
    private final By filterForm       = By.id("filterForm");
    private final By loadingOverlay   = By.id("loadingOverlay");
    private final By lblEmpty         = By.cssSelector("#productList p.text-center");

    // Sort locators — dropdown góc phải
    private final By btnSortToggle    = By.cssSelector(".catalog-sort button");
    private final By sortOptionsMenu  = By.cssSelector(".catalog-sort-menu");
    private final By sortNewest       = By.xpath("//a[contains(@onclick,\"updateSort('newest'\")]");
    private final By sortOldest       = By.xpath("//a[contains(@onclick,\"updateSort('oldest'\")]");

    // ----------------------------------------------------------------
    // Navigation
    // ----------------------------------------------------------------

    /** Mở trang catalog trực tiếp. URL: /catalog/ */
    public void open() {
        DriverManager.getDriver().get(Constant.BASE_URL + "/catalog/");
    }

    /** Mở catalog với filter category. */
    public void openWithCategory(String categoryId) {
        DriverManager.getDriver().get(Constant.BASE_URL + "/catalog/?category=" + categoryId);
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

    /**
     * Click nut "So sanh" cua san pham theo index (0-based).
     * Dung JavascriptExecutor de scroll + click, tranh bi compare bar che mat.
     */
    public void addToCompare(int index) {
        List<WebElement> products = DriverManager.getDriver().findElements(rowProducts);
        if (index < products.size()) {
            WebElement btn = products.get(index).findElement(By.cssSelector("button.compare-btn"));
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
            sleep(300);
            js.executeScript("arguments[0].click();", btn);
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
    // Filter Actions
    // ----------------------------------------------------------------

    /**
     * Check checkbox lọc theo số lõi lọc.
     * Checkbox HTML: <input type="checkbox" name="core" value="3">
     * Sau khi click → AJAX load → chờ loading xong.
     */
    public void filterByCore(String coreValue) {
        String xpath = "//input[@name='core' and @value='" + coreValue + "']";
        WebElement checkbox = DriverManager.getDriver().findElement(By.xpath(xpath));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        waitForAjaxLoad();
    }

    /**
     * Check checkbox lọc theo khoảng giá.
     * Checkbox HTML: <input type="checkbox" name="price" value="4-6">
     * Sau khi click → AJAX load → chờ loading xong.
     */
    public void filterByPrice(String priceRange) {
        String xpath = "//input[@name='price' and @value='" + priceRange + "']";
        WebElement checkbox = DriverManager.getDriver().findElement(By.xpath(xpath));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        waitForAjaxLoad();
    }

    // ----------------------------------------------------------------
    // Sort Actions
    // ----------------------------------------------------------------

    /**
     * Goi truc tiep updateSort('newest','Mới nhất') qua JS
     * de tranh loi window.onclick dong dropdown truoc khi option duoc click.
     */
    public void sortByNewest() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("updateSort('newest','Mới nhất')");
        waitForAjaxLoad();
    }

    /**
     * Goi truc tiep updateSort('oldest','Cũ nhất') qua JS
     * de tranh loi window.onclick dong dropdown truoc khi option duoc click.
     */
    public void sortByOldest() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("updateSort('oldest','Cũ nhất')");
        waitForAjaxLoad();
    }

    // ----------------------------------------------------------------
    // Pagination Actions
    // ----------------------------------------------------------------

    /**
     * Click sang trang tiếp theo.
     * Pagination HTML: <a class="pagination-link" data-page="2">
     */
    public void goToNextPage() {
        List<WebElement> links = DriverManager.getDriver().findElements(
                By.cssSelector(".catalog-pagination a.pagination-link"));
        for (WebElement link : links) {
            String page = link.getAttribute("data-page");
            if (page != null) {
                link.click();
                waitForAjaxLoad();
                return;
            }
        }
    }

    /**
     * Click sang trang theo số trang.
     */
    public void goToPage(int pageNum) {
        List<WebElement> links = DriverManager.getDriver().findElements(
                By.cssSelector(".catalog-pagination a.pagination-link"));
        for (WebElement link : links) {
            String page = link.getAttribute("data-page");
            if (page != null && page.equals(String.valueOf(pageNum))) {
                link.click();
                waitForAjaxLoad();
                return;
            }
        }
    }

    // ----------------------------------------------------------------
    // Wait Helper
    // ----------------------------------------------------------------

    /**
     * Chờ AJAX loading overlay biến mất (loading xong).
     * Overlay: #loadingOverlay có class "active" khi đang load.
     */
    private void waitForAjaxLoad() {
        try {
            WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5));
            wait.until(ExpectedConditions.attributeContains(loadingOverlay, "class", "active"));
            wait.until(ExpectedConditions.not(
                    ExpectedConditions.attributeContains(loadingOverlay, "class", "active")));
        } catch (Exception ignored) {
            sleep(1000);
        }
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    // ----------------------------------------------------------------
    // Breadcrumb Getters — Lấy text breadcrumb trên trang catalog
    // ----------------------------------------------------------------

    /**
     * Lấy text của link "Trang chủ" trong breadcrumb.
     * Dùng để assert điều hướng breadcrumb đúng: "Trang chủ > Máy lọc nước".
     */
    public String getBreadcrumbHomeText() {
        return DriverManager.getDriver().findElement(breadcrumbHome).getText().trim();
    }

    /**
     * Lấy text của mục hiện tại trong breadcrumb (thẻ <b>).
     * Khi vào /catalog/ mặc định sẽ là "Máy lọc nước",
     * khi có category sẽ là tên category đó.
     */
    public String getBreadcrumbCurrentText() {
        return DriverManager.getDriver().findElement(breadcrumbCurrent).getText().trim();
    }

    // ----------------------------------------------------------------
    // Product Component Checkers — Kiểm tra từng thành phần của sản phẩm
    // ----------------------------------------------------------------

    /**
     * Kiểm tra sản phẩm thứ index có hình ảnh hay không.
     * Tìm thẻ <img> bên trong article.catalog-card.
     */
    public boolean hasProductImage(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index >= cards.size()) return false;
        return !cards.get(index).findElements(By.tagName("img")).isEmpty();
    }

    /**
     * Kiểm tra sản phẩm thứ index có nút "Tìm hiểu thêm" hay không.
     * Tìm thẻ <a class="account-btn-dark"> bên trong article.catalog-card.
     */
    public boolean hasViewDetailButton(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index >= cards.size()) return false;
        return !cards.get(index).findElements(By.cssSelector("a.account-btn-dark")).isEmpty();
    }

    /**
     * Kiểm tra sản phẩm thứ index có nút giỏ hàng hay không.
     * Tìm form.ajax-cart-form > button bên trong article.catalog-card.
     * Lưu ý: nút chỉ hiển thị khi user KHÔNG phải staff ( {% if not user.is_staff %} ).
     */
    public boolean hasCartButton(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index >= cards.size()) return false;
        return !cards.get(index).findElements(By.cssSelector("form.ajax-cart-form button")).isEmpty();
    }

    /**
     * Click nut gio hang (them vao gio) cua san pham theo index (0-based).
     * Nut nam trong form.ajax-cart-form > button.
     * Dung JavascriptExecutor de scroll + click.
     */
    public void addToCart(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index < cards.size()) {
            WebElement btn = cards.get(index).findElement(By.cssSelector("form.ajax-cart-form button"));
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
            sleep(300);
            js.executeScript("arguments[0].click();", btn);
            sleep(500);
        }
    }

    /**
     * Kiểm tra sản phẩm thứ index có nút "So sánh" hay không.
     * Tìm button.compare-btn bên trong article.catalog-card.
     */
    public boolean hasCompareButton(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index >= cards.size()) return false;
        return !cards.get(index).findElements(By.cssSelector("button.compare-btn")).isEmpty();
    }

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

    /** Lấy thông báo khi danh sách trống (không có SP match filter). */
    public String getEmptyMessage() {
        try {
            return DriverManager.getDriver().findElement(lblEmpty).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Kiểm tra có thông báo danh sách trống không. */
    public boolean hasEmptyMessage() {
        return !DriverManager.getDriver().findElements(lblEmpty).isEmpty();
    }

    /** Kiểm tra URL có chứa query param cụ thể không. */
    public boolean urlContainsParam(String param) {
        return DriverManager.getDriver().getCurrentUrl().contains(param);
    }

    /** Lấy giá sản phẩm theo index (0-based). */
    public String getProductPrice(int index) {
        List<WebElement> prices = DriverManager.getDriver().findElements(lblProductPrice);
        return index < prices.size() ? prices.get(index).getText().trim() : "";
    }

    /** Lấy tên sản phẩm theo index (0-based). */
    public String getProductName(int index) {
        List<WebElement> names = DriverManager.getDriver().findElements(lblProductName);
        return index < names.size() ? names.get(index).getText().trim() : "";
    }

    /** Kiểm tra có phân trang không. */
    public boolean hasPagination() {
        return !DriverManager.getDriver().findElements(
                By.cssSelector(".catalog-pagination")).isEmpty();
    }

    // ----------------------------------------------------------------
    // Data Collection Getters — Lay du lieu de thu thap truoc khi test filter
    // ----------------------------------------------------------------

    /**
     * Lay danh sach URL chi tiet cua tat ca san pham dang hien thi tren trang catalog.
     * Moi SP co nut "Tim hieu them" (a.account-btn-dark) voi href tro den /product/<slug>/.
     * @return danh sach URL tuyet doi (VD: http://localhost:8000/product/dahuka-d10-1/)
     */
    public List<String> getProductDetailUrls() {
        List<WebElement> links = DriverManager.getDriver().findElements(
                By.cssSelector("article.catalog-card a.account-btn-dark"));
        return links.stream()
                .map(link -> link.getAttribute("href"))
                .toList();
    }

    /**
     * Lay danh sach ten tat ca san pham dang hien thi tren trang catalog.
     * Dùng de so sanh voi du lieu da thu thap sau khi loc.
     * @return danh sach ten SP (VD: ["Dahuka D10-1", "Dahuka D9 Pro", ...])
     */
    public List<String> getProductNames() {
        return DriverManager.getDriver().findElements(lblProductName).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    /**
     * Lay gia san pham dang so nguyen tu data-price attribute cua catalog card.
     * HTML: data-price="3000000đ" → parse ra 3000000.
     * Dùng de verify filter gia chinh xac thay vi chi kiem tra URL.
     * @param index vi tri SP (0-based)
     * @return gia dang so nguyen (VD: 3000000), hoac 0 neu khong parse duoc.
     */
    public int getProductPriceValue(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        if (index >= cards.size()) return 0;
        String raw = cards.get(index).getAttribute("data-price");
        if (raw == null || raw.isEmpty()) return 0;
        return Integer.parseInt(raw.replace("đ", "").replace(".", "").replace(",", "").trim());
    }

    // ----------------------------------------------------------------
    // Compare Bar Getters — Kiem tra thanh so sanh
    // ----------------------------------------------------------------

    /**
     * Lay data-id cua san pham theo index (0-based).
     * HTML: <article class="catalog-card" data-id="5">
     */
    public String getProductId(int index) {
        List<WebElement> cards = DriverManager.getDriver().findElements(rowProducts);
        return index < cards.size() ? cards.get(index).getAttribute("data-id") : "";
    }

    /**
     * Kiem tra thanh compare bar co active (hien thi) khong.
     * Khi co SP trong list, bar se co class "active".
     */
    public boolean isCompareBarActive() {
        try {
            WebElement bar = DriverManager.getDriver().findElement(compareBar);
            return bar.getAttribute("class").contains("active");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Lay so luong thumbnail san pham trong thanh so sanh.
     * Moi SP duoc render la 1 div.compare-item-card (khong co class empty-slot).
     */
    public int getCompareBarItemCount() {
        try {
            List<WebElement> items = DriverManager.getDriver()
                    .findElements(By.cssSelector("#compareItemsList .compare-item-card:not(.empty-slot)"));
            return items.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Lay data-id cua thumbnail SP trong thanh so sanh theo index.
     * HTML: <div class="compare-item-card"><div class="remove-item" data-id="5">
     */
    public String getCompareBarItemId(int index) {
        try {
            List<WebElement> items = DriverManager.getDriver()
                    .findElements(By.cssSelector("#compareItemsList .compare-item-card:not(.empty-slot) .remove-item"));
            return index < items.size() ? items.get(index).getAttribute("data-id") : "";
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Lay so luong slot trong (empty-slot) trong thanh so sanh.
     */
    public int getCompareBarEmptySlotCount() {
        try {
            List<WebElement> slots = DriverManager.getDriver()
                    .findElements(By.cssSelector("#compareItemsList .compare-item-card.empty-slot"));
            return slots.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Lay gia tri opacity cua nut "So sanh ngay".
     * Khi < 2 SP: opacity = "0.5" (bi vo hieu hoa).
     * Khi >= 2 SP: opacity = "1" (co the click).
     */
    public String getCompareBtnOpacity() {
        try {
            WebElement btn = DriverManager.getDriver().findElement(btnCompareGo);
            return btn.getCssValue("opacity");
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Lay text thong bao toast hien thi.
     * Toast duoc tao dong boi showToast(), chua <span>message</span>.
     * Can wait vi toast duoc tao sau khi click.
     */
    public String getToastMessage() {
        try {
            WebDriverWait wait = new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(3));
            wait.until(ExpectedConditions.presenceOfElementLocated(toastMessage));
            return DriverManager.getDriver().findElement(toastMessage).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Kiem tra co toast hien thi khong.
     */
    public boolean hasToast() {
        return !DriverManager.getDriver().findElements(toastMessage).isEmpty();
    }

    /**
     * Xoa danh sach so sanh trong localStorage va dong bo hoa lai thanh bar.
     */
    public void clearCompareItems() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript("localStorage.removeItem('compareItems'); if(typeof syncGlobalCompare==='function') syncGlobalCompare();");
        sleep(500);
    }

    /**
     * Click nut "Xoa tat ca" tren thanh so sanh.
     */
    public void clickClearAll() {
        try {
            DriverManager.getDriver().findElement(btnClearAll).click();
            sleep(500);
        } catch (Exception ignored) {
        }
    }

    /**
     * Lay gia tri compareItems tu localStorage.
     * @return chuoi JSON hoac "[]" neu rong.
     */
    public String getCompareItemsFromStorage() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            Object val = js.executeScript("return localStorage.getItem('compareItems');");
            return val != null ? val.toString() : "[]";
        } catch (Exception e) {
            return "[]";
        }
    }
}
