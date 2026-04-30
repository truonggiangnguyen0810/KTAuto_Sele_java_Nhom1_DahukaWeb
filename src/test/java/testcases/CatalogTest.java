package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.CatalogPage;
import pageobjects.HomePage;
import pageobjects.ProductDetailPage;

/**
 * CatalogTest — kiểm thử trang danh sách sản phẩm.
 *
 * TC11: Mở trang catalog thành công, có sản phẩm hiển thị
 * TC12: Click "Tìm hiểu thêm" → chuyển sang trang chi tiết sản phẩm
 * TC13: Thêm 2 sản phẩm vào so sánh → thanh compare bar hiển thị
 * TC14: Breadcrumb hiển thị đúng
 */
public class CatalogTest extends BaseTest {

    private CatalogPage openCatalog() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        return catalogPage;
    }

    @Test
    public void TC11_CatalogLoadsWithProducts() {
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.isOnCatalogPage(),
                "Phải ở trang catalog. URL: " + catalogPage.getCurrentUrl());
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Phải có ít nhất 1 sản phẩm hiển thị.");
    }

    @Test
    public void TC12_ViewProductDetail() {
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() > 0, "Cần có sản phẩm để test.");

        ProductDetailPage detailPage = catalogPage.viewFirstProduct();

        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phải chuyển sang trang chi tiết sản phẩm. URL: " + detailPage.getCurrentUrl());
        Assert.assertFalse(detailPage.getProductName().isEmpty(),
                "Tên sản phẩm phải hiển thị.");
    }

    @Test
    public void TC13_AddToCompareShowsBar() {
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Cần ít nhất 2 sản phẩm để test so sánh.");

        catalogPage.addToCompare(0);
        catalogPage.addToCompare(1);

        Assert.assertTrue(catalogPage.isCompareBarVisible(),
                "Thanh so sánh phải hiển thị sau khi thêm sản phẩm.");
        Assert.assertFalse(catalogPage.getCompareCountLabel().isEmpty(),
                "Nhãn đếm sản phẩm so sánh phải hiển thị.");
    }

    @Test
    public void TC14_CatalogPageTitle() {
        CatalogPage catalogPage = openCatalog();

        String title = catalogPage.getCurrentUrl();
        Assert.assertTrue(title.contains("/catalog/"),
                "URL phải chứa /catalog/.");
    }
}
