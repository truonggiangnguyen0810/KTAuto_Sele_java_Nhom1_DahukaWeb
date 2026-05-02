package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ComparisonPage extends GeneralPage {

    private final By rowProductHeaders = By.cssSelector(".compare-product-header");
    private final By lblProductNames   = By.cssSelector(".compare-product-header h3");
    private final By rowSpecRows       = By.cssSelector("tr.spec-row");
    private final By lblSpecNames      = By.cssSelector("td.spec-name");
    private final By btnContinue       = By.cssSelector("a.account-btn-outline");

    private final By pageTitle           = By.cssSelector("h1.page-title");
    private final By breadcrumb          = By.cssSelector("nav.page-breadcrumbs");
    private final By breadcrumbCurrent   = By.cssSelector("nav.page-breadcrumbs b");
    private final By breadcrumbLinks     = By.cssSelector("nav.page-breadcrumbs a");
    private final By selectionModal      = By.id("selectionModal");
    private final By modalHeaderEl       = By.cssSelector("#selectionModal .modal-header h2");
    private final By modalProductItems   = By.cssSelector("#selectionModal .product-item-mini");
    private final By comparePrices       = By.cssSelector(".compare-product-header .compare-price");
    private final By removeButtons       = By.cssSelector(".remove-compare-item");
    private final By buyNowButtons       = By.cssSelector(".btn-dahuka-main");
    private final By changeButtons       = By.cssSelector(".compare-product-header .btn-ghost");
    private final By addProductSlots     = By.cssSelector(".fa-plus-circle");

    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "comparison/");
    }

    public CatalogPage clickContinueShopping() {
        DriverManager.getDriver().findElement(btnContinue).click();
        return new CatalogPage();
    }

    public int getProductCount() {
        return DriverManager.getDriver().findElements(rowProductHeaders).size();
    }

    public int getActualProductCount() {
        return DriverManager.getDriver().findElements(lblProductNames).size();
    }

    public String getProductName(int index) {
        List<WebElement> names = DriverManager.getDriver().findElements(lblProductNames);
        return index < names.size() ? names.get(index).getText().trim() : "";
    }

    public int getSpecRowCount() {
        return DriverManager.getDriver().findElements(rowSpecRows).size();
    }

    public boolean isOnComparisonPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/comparison/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }

    public String getPageTitle() {
        return DriverManager.getDriver().findElement(pageTitle).getText().trim();
    }

    public String getBreadcrumbHomeText() {
        List<WebElement> links = DriverManager.getDriver().findElements(breadcrumbLinks);
        return !links.isEmpty() ? links.get(0).getText().trim() : "";
    }

    public String getBreadcrumbProductLinkText() {
        List<WebElement> links = DriverManager.getDriver().findElements(breadcrumbLinks);
        return links.size() >= 2 ? links.get(1).getText().trim() : "";
    }

    public String getBreadcrumbCurrentText() {
        return DriverManager.getDriver().findElement(breadcrumbCurrent).getText().trim();
    }

    public String getProductPrice(int index) {
        List<WebElement> prices = DriverManager.getDriver().findElements(comparePrices);
        return index < prices.size() ? prices.get(index).getText().trim() : "";
    }

    public boolean hasProductImage(int index) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (boolean) js.executeScript(
                "var names = document.querySelectorAll('.compare-product-header h3');" +
                "if (arguments[0] >= names.length) return false;" +
                "var th = names[arguments[0]].closest('th');" +
                "var img = th.querySelector('a img');" +
                "return img !== null && img.src.length > 0;", index);
    }

    public List<String> getAllSpecNames() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (List<String>) js.executeScript(
                "var names = document.querySelectorAll('tr.spec-row td.spec-name');" +
                "var result = [];" +
                "for (var i = 0; i < names.length; i++) result.push(names[i].textContent.trim());" +
                "return result;");
    }

    public List<String> getSpecValuesForProduct(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (List<String>) js.executeScript(
                "var rows = document.querySelectorAll('tr.spec-row');" +
                "var result = [];" +
                "for (var r = 0; r < rows.length; r++) {" +
                "  var vals = rows[r].querySelectorAll('td.spec-value');" +
                "  if (arguments[0] < vals.length) result.push(vals[arguments[0]].textContent.trim());" +
                "  else result.push('');" +
                "}" +
                "return result;", productIndex);
    }

    /** Kiem tra tat ca spec-value trong bang so sanh deu rong. */
    public boolean areAllSpecValuesEmpty() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (boolean) js.executeScript(
                "var vals = document.querySelectorAll('tr.spec-row td.spec-value');" +
                "for (var i = 0; i < vals.length; i++) {" +
                "  if (vals[i].textContent.trim() !== '') return false;" +
                "}" +
                "return true;");
    }

    public int getRemoveButtonCount() {
        return DriverManager.getDriver().findElements(removeButtons).size();
    }

    public int getBuyNowButtonCount() {
        return DriverManager.getDriver().findElements(buyNowButtons).size();
    }

    public int getChangeButtonCount() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return ((Number) js.executeScript(
                "var btns = document.querySelectorAll('.compare-product-header .btn-ghost');" +
                "var count = 0;" +
                "for (var i = 0; i < btns.length; i++) {" +
                "  if (btns[i].textContent.trim() === 'Thay đổi') count++;" +
                "}" +
                "return count;")).intValue();
    }

    public boolean hasAddProductSlot() {
        return !DriverManager.getDriver().findElements(addProductSlots).isEmpty();
    }

    public int getAddProductSlotCount() {
        return DriverManager.getDriver().findElements(addProductSlots).size();
    }

    public void clickRemoveButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript(
                "var headers = document.querySelectorAll('th.compare-product-header');" +
                "var realIdx = 0;" +
                "for (var i = 0; i < headers.length; i++) {" +
                "  if (headers[i].querySelector('.remove-compare-item')) {" +
                "    if (realIdx === arguments[0]) {" +
                "      headers[i].querySelector('.remove-compare-item').click();" +
                "      return;" +
                "    }" +
                "    realIdx++;" +
                "  }" +
                "}", productIndex);
        sleep(2000);
    }

    public void clickChangeButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript(
                "var headers = document.querySelectorAll('th.compare-product-header');" +
                "var realIdx = 0;" +
                "for (var i = 0; i < headers.length; i++) {" +
                "  if (headers[i].querySelector('.remove-compare-item')) {" +
                "    if (realIdx === arguments[0]) {" +
                "      var btns = headers[i].querySelectorAll('.btn-ghost');" +
                "      for (var j = 0; j < btns.length; j++) {" +
                "        if (btns[j].textContent.trim() === 'Thay đổi') { btns[j].click(); return; }" +
                "      }" +
                "    }" +
                "    realIdx++;" +
                "  }" +
                "}", productIndex);
        sleep(500);
    }

    public void clickAddProductSlot() {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript(
                "var headers = document.querySelectorAll('th.compare-product-header');" +
                "for (var i = 0; i < headers.length; i++) {" +
                "  if (headers[i].querySelector('.fa-plus-circle')) {" +
                "    headers[i].click();" +
                "    return;" +
                "  }" +
                "}");
        sleep(500);
    }

    public boolean isModalActive() {
        try {
            WebElement modal = DriverManager.getDriver().findElement(selectionModal);
            String cls = modal.getAttribute("class");
            return cls != null && cls.contains("active");
        } catch (Exception e) {
            return false;
        }
    }

    public String getModalHeader() {
        try {
            return DriverManager.getDriver().findElement(modalHeaderEl).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public int getModalProductCount() {
        return DriverManager.getDriver().findElements(modalProductItems).size();
    }

    public String getModalProductName(int index) {
        List<WebElement> items = DriverManager.getDriver().findElements(modalProductItems);
        if (index >= items.size()) return "";
        try {
            return items.get(index).findElement(By.cssSelector("h4")).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public void clickModalProduct(int index) {
        List<WebElement> items = DriverManager.getDriver().findElements(modalProductItems);
        if (index < items.size()) {
            items.get(index).click();
        }
        sleep(2000);
    }

    public void waitForPageReady() {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
                    .until(ExpectedConditions.presenceOfElementLocated(pageTitle));
        } catch (Exception e) {
            sleep(2000);
        }
    }

    public boolean hasBuyNowButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (boolean) js.executeScript(
                "var names = document.querySelectorAll('.compare-product-header h3');" +
                "if (arguments[0] >= names.length) return false;" +
                "var th = names[arguments[0]].closest('th');" +
                "return th.querySelector('.btn-dahuka-main') !== null;", productIndex);
    }

    public CartPage clickBuyNowButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        js.executeScript(
                "var names = document.querySelectorAll('.compare-product-header h3');" +
                "if (arguments[0] >= names.length) return;" +
                "var th = names[arguments[0]].closest('th');" +
                "var btn = th.querySelector('.btn-dahuka-main');" +
                "if (btn) btn.click();", productIndex);
        sleep(2000);
        return new CartPage();
    }

    public boolean hasChangeButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (boolean) js.executeScript(
                "var names = document.querySelectorAll('.compare-product-header h3');" +
                "if (arguments[0] >= names.length) return false;" +
                "var th = names[arguments[0]].closest('th');" +
                "var btns = th.querySelectorAll('.btn-ghost');" +
                "for (var j = 0; j < btns.length; j++) {" +
                "  if (btns[j].textContent.trim() === 'Thay đổi') return true;" +
                "}" +
                "return false;", productIndex);
    }

    public boolean hasRemoveButton(int productIndex) {
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
        return (boolean) js.executeScript(
                "var names = document.querySelectorAll('.compare-product-header h3');" +
                "if (arguments[0] >= names.length) return false;" +
                "var th = names[arguments[0]].closest('th');" +
                "return th.querySelector('.remove-compare-item') !== null;", productIndex);
    }

    /** Dong modal #selectionModal. */
    public void closeModal() {
        try {
            DriverManager.getDriver().findElement(By.cssSelector(".btn-close-modal")).click();
            sleep(500);
        } catch (Exception e) {
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript("closeSelectionModal();");
            sleep(500);
        }
    }

    /** Lay danh sach ten tat ca SP trong modal. */
    public List<String> getAllModalProductNames() {
        List<String> names = new ArrayList<>();
        List<WebElement> items = DriverManager.getDriver().findElements(modalProductItems);
        for (WebElement item : items) {
            try {
                names.add(item.findElement(By.cssSelector("h4")).getText().trim());
            } catch (Exception e) {
                names.add("");
            }
        }
        return names;
    }
}
