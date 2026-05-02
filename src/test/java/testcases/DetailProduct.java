package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import common.DriverManager;
import pageobjects.CatalogPage;
import pageobjects.CartPage;
import pageobjects.ProductDetailPage;

import java.util.ArrayList;
import java.util.List;

public class DetailProduct extends BaseTest {

    private CatalogPage openCatalog() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        return catalogPage;
    }

    // ==================== PRO_DETAIL1 ====================

    @Test
    public void PRO_DETAIL1_BreadcrumbVaTenSPKhopNhau() {
        // Step 1: Mo catalog va ghi nhan ten SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");

        String catalogName = catalogPage.getFirstProductName();
        Assert.assertFalse(catalogName.isEmpty(),
                "Ten SP tren catalog khong duoc rong.");
        System.out.println("[PRO_DETAIL1] Ten SP tren catalog = \"" + catalogName + "\"");

        // Step 2: Click "Tim hieu them" → chuyen sang trang chi tiet
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai chuyen sang trang chi tiet. URL: " + detailPage.getCurrentUrl());
        System.out.println("[PRO_DETAIL1] Step 2: Da chuyen sang trang chi tiet");

        // Step 3: Lay ten SP tu h1.product-display-name
        String detailName = detailPage.getProductName();
        Assert.assertFalse(detailName.isEmpty(),
                "Ten SP tren trang chi tiet khong duoc rong.");
        System.out.println("[PRO_DETAIL1] Step 3: Ten SP tren detail = \"" + detailName + "\"");

        // Step 4: Lay muc cuoi breadcrumb (the <b>)
        String breadcrumbCurrent = detailPage.getBreadcrumbCurrentText();
        Assert.assertFalse(breadcrumbCurrent.isEmpty(),
                "Breadcrumb cuoi khong duoc rong.");
        System.out.println("[PRO_DETAIL1] Step 4: Breadcrumb cuoi = \"" + breadcrumbCurrent + "\"");

        // Step 5: Ca 3 phai trung nhau
        Assert.assertEquals(detailName, catalogName,
                "Ten SP detail phai khop ten SP catalog. Detail: '" + detailName + "', Catalog: '" + catalogName + "'");
        Assert.assertEquals(breadcrumbCurrent, catalogName,
                "Breadcrumb cuoi phai khop ten SP catalog. Breadcrumb: '" + breadcrumbCurrent + "', Catalog: '" + catalogName + "'");
        System.out.println("[PRO_DETAIL1] Step 5: Catalog == Detail == Breadcrumb -> PASSED");
    }

    // ==================== PRO_DETAIL2 ====================

    @Test
    public void PRO_DETAIL2_ThongTinDayDu() {
        // Step 1: Mo catalog va ghi nhan gia SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");

        int catalogPrice = catalogPage.getProductPriceValue(0);
        System.out.println("[PRO_DETAIL2] Gia SP tren catalog = " + catalogPrice);

        // Step 2: Vao trang chi tiet
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai o trang chi tiet.");

        // Step 3: Kiem tra ten SP (h1)
        String name = detailPage.getProductName();
        Assert.assertFalse(name.isEmpty(),
                "Ten san pham phai hien thi.");
        System.out.println("[PRO_DETAIL2] Step 3: Ten SP = \"" + name + "\"");

        // Step 4: Kiem tra ma SKU
        String sku = detailPage.getProductSku();
        Assert.assertTrue(sku.contains("Mã sản phẩm") || sku.toLowerCase().contains("mã sản phẩm"),
                "Ma SP phai chua 'Ma san pham'. Thuc te: '" + sku + "'");
        Assert.assertTrue(sku.length() > "Mã sản phẩm: ".length(),
                "Ma SP phai co gia tri sau 'Ma san pham: '. Thuc te: '" + sku + "'");
        System.out.println("[PRO_DETAIL2] Step 4: SKU = \"" + sku + "\"");

        // Step 5: Kiem tra mo ta ngan
        String desc = detailPage.getShortDescription();
        Assert.assertFalse(desc.isEmpty(),
                "Mo ta san pham phai hien thi.");
        System.out.println("[PRO_DETAIL2] Step 5: Mo ta = \"" + desc + "\"");

        // Step 6: Kiem tra gia > 0 (lay tu catalog truoc khi vao)
        Assert.assertTrue(catalogPrice > 0,
                "Gia san pham phai lon hon 0. Thuc te: " + catalogPrice);
        System.out.println("[PRO_DETAIL2] Step 6: Gia = " + catalogPrice + " -> PASSED");
    }

    // ==================== PRO_DETAIL3 ====================

    @Test
    public void PRO_DETAIL3_ClickThumbnailAnhChinhThayDoi() {
        // Step 1: Vao trang chi tiet SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();

        // Step 2: Kiem tra co it nhat 2 thumbnail
        int thumbCount = detailPage.getThumbnailCount();
        Assert.assertTrue(thumbCount >= 2,
                "Can it nhat 2 thumbnail de test. Thuc te: " + thumbCount);
        System.out.println("[PRO_DETAIL3] Step 2: So thumbnail = " + thumbCount);

        // Step 3: Lay src anh chinh ban dau
        String originalSrc = detailPage.getMainImageSrc();
        Assert.assertFalse(originalSrc.isEmpty(),
                "Anh chinh phai co src.");
        System.out.println("[PRO_DETAIL3] Step 3: Main image src ban dau = " + originalSrc);

        // Step 4: Click thumbnail thu 2 → anh chinh phai thay doi
        detailPage.clickThumbnail(1);
        sleep(500);
        String newSrc = detailPage.getMainImageSrc();
        Assert.assertNotEquals(newSrc, originalSrc,
                "Anh chinh phai thay doi khi click thumbnail khac. Src van nhu cu: " + newSrc);
        System.out.println("[PRO_DETAIL3] Step 4: Sau click thumb[1], src = " + newSrc + " (da thay doi)");

        // Step 5: Click thumbnail thu 1 → anh chinh phai tro ve ban dau
        detailPage.clickThumbnail(0);
        sleep(500);
        String restoredSrc = detailPage.getMainImageSrc();
        Assert.assertEquals(restoredSrc, originalSrc,
                "Anh chinh phai tro ve src ban dau khi click thumbnail dau. Expected: " + originalSrc + ", Actual: " + restoredSrc);
        System.out.println("[PRO_DETAIL3] Step 5: Sau click thumb[0], src tro ve ban dau -> PASSED");
    }

    // ==================== PRO_DETAIL4 ====================

    @Test
    public void PRO_DETAIL4_ThemGioHangHienThongBao() {
        // Step 1: Vao trang chi tiet SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");
        String expectedName = catalogPage.getFirstProductName();
        System.out.println("[PRO_DETAIL4] Ten SP = \"" + expectedName + "\"");

        ProductDetailPage detailPage = catalogPage.viewFirstProduct();
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai o trang chi tiet.");

        // Step 2: Click "Them vao gio hang"
        detailPage.clickAddToCart();
        System.out.println("[PRO_DETAIL4] Step 2: Bam 'Them vao gio hang'");

        // Step 3: Kiem tra toast thong bao
        String toast = detailPage.getToastMessage();
        Assert.assertEquals(toast, "Đã thêm " + expectedName + " vào giỏ hàng",
                "Toast phai bằng 'Đã thêm " + expectedName + " vào giỏ hàng'. Thực tế: '" + toast + "'");
        System.out.println("[PRO_DETAIL4] Step 3: Toast = \"" + toast + "\"");
    }

    // ==================== PRO_DETAIL5 ====================

    /**
     * PRO_DETAIL5 — Mua ngay tu trang chi tiet SP → kiem tra gio hang tang dung 1.
     * Khong can dang nhap.
     *
     * Step 1: Mo catalog → lay ten SP dau tien + URL chi tiet
     * Step 2: Mo gio hang → tim SP theo ten → ghi nhan qtyBefore (0 neu khong co)
     * Step 3: Vao trang chi tiet SP (dung URL tu catalog)
     * Step 4: Ten SP tren detail == ten SP tu catalog
     * Step 5: Bam "Mua ngay"
     * Step 6: Tim SP trong gio theo ten (khong theo vi tri)
     * Step 7: qtyAfter == qtyBefore + 1
     */
    @Test
    public void PRO_DETAIL5_BuyNowIncreasesCartQuantity() {
        // Step 1: Mo catalog, lay ten + URL SP dau tien
        CatalogPage catalogPage = openCatalog();
        sleep(1000);

        String productName = catalogPage.getFirstProductName();
        Assert.assertFalse(productName.isEmpty(), "Catalog phai co it nhat 1 san pham.");
        String productDetailUrl = catalogPage.getProductDetailUrls().get(0);
        System.out.println("[PRO_DETAIL5] Step 1: Catalog — ten SP = '" + productName + "'");
        System.out.println("[PRO_DETAIL5] Step 1: URL detail = " + productDetailUrl);

        // Step 2: Mo gio hang, tim SP theo ten → ghi nhan qtyBefore
        CartPage cartPage = new CartPage();
        cartPage.open();

        int qtyBefore = cartPage.getItemQuantityByName(productName);
        System.out.println("[PRO_DETAIL5] Step 2: Cart — qtyBefore = " + qtyBefore);

        // Step 3: Vao trang chi tiet SP
        DriverManager.getDriver().get(productDetailUrl);
        ProductDetailPage detailPage = new ProductDetailPage();


        // Step 4: Ten SP tren detail phai khop
        String detailName = detailPage.getProductName();
        Assert.assertEquals(detailName.trim().toLowerCase(), productName.trim().toLowerCase(),
                "Ten SP tren trang chi tiet phai khop voi ten SP tu catalog.");
        System.out.println("[PRO_DETAIL5] Step 3-4: Detail — ten SP khop = '" + detailName + "'");

        // Step 5: Bam "Mua ngay"
        CartPage cartAfter = detailPage.clickBuyNow();
        System.out.println("[PRO_DETAIL5] Step 5: Da bam 'Mua ngay'");

        // Step 6: Tim SP trong gio theo ten
        Assert.assertTrue(cartAfter.hasItemByName(productName),
                "Phai tim thay SP '" + productName + "' trong gio hang sau khi mua.");
        System.out.println("[PRO_DETAIL5] Step 6: Tim thay SP '" + productName + "' trong gio");

        // Step 7: SP vua mua phai duoc mac dinh checked
        Assert.assertTrue(cartAfter.isItemCheckedByName(productName),
                "SP '" + productName + "' phai duoc mac dinh checked sau khi mua.");
        System.out.println("[PRO_DETAIL5] Step 7: SP '" + productName + "' da duoc checked (selected)");

        // Step 8: So luong tang dung 1
        int qtyAfter = cartAfter.getItemQuantityByName(productName);
        Assert.assertEquals(qtyAfter, qtyBefore + 1,
                "So luong moi phai bang qtyBefore + 1. Before=" + qtyBefore + " After=" + qtyAfter);
        System.out.println("[PRO_DETAIL5] Step 8: qtyAfter = " + qtyAfter + " (ky vong " + (qtyBefore + 1) + ") -> PASSED");
    }

    // ==================== PRO_DETAIL6 ====================

    @Test
    public void PRO_DETAIL6_TabThongSoHienThiDayDuThongSo() {
        // Step 1: Mo trang chi tiet SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai o trang chi tiet.");
        System.out.println("[PRO_DETAIL6] Step 1: Da mo trang chi tiet");

        // Step 2: Tab "Thong so" mac dinh active
        Assert.assertTrue(detailPage.isTabContentActive("thong-so"),
                "Tab 'Thong so' phai active mac dinh.");
        System.out.println("[PRO_DETAIL6] Step 2: Tab 'Thong so' active");

        // Step 3: Lay tat ca spec-label va spec-value
        List<String> labels = detailPage.getAllSpecLabels();
        List<String> values = detailPage.getAllSpecValues();
        Assert.assertTrue(labels.size() > 0,
                "Phai co it nhat 1 spec-label trong bang thong so.");
        Assert.assertEquals(values.size(), labels.size(),
                "So luong spec-value phai bang so luong spec-label. Labels: " + labels.size() + ", Values: " + values.size());
        System.out.println("[PRO_DETAIL6] Step 3: So cap spec = " + labels.size());
        for (int i = 0; i < labels.size(); i++) {
            System.out.println("[PRO_DETAIL6]   " + labels.get(i) + " = " + values.get(i));
        }

        // Step 4: Kiem tra tat ca cac label mong doi deu co mat
        String[] expectedLabels = {
                "Công suất lọc", "Công nghệ lọc", "Dung tích bình chứa",
                "Nhiệt độ nước nóng", "Nhiệt độ nước lạnh", "Số lõi lọc",
                "Kích thước", "Khối lượng", "Năm ra mắt", "Nơi sản xuất", "Bảo hành"
        };

        List<String> missingLabels = new ArrayList<>();
        for (String expected : expectedLabels) {
            if (!labels.contains(expected)) {
                missingLabels.add(expected);
            }
        }
        Assert.assertTrue(missingLabels.isEmpty(),
                "Thieu cac spec-label: " + missingLabels + ". Labels hien co: " + labels);
        System.out.println("[PRO_DETAIL6] Step 4: Tat ca " + expectedLabels.length + " label deu co mat");

        // Step 5: Moi spec-label phai co spec-value khong rong
        for (int i = 0; i < labels.size(); i++) {
            Assert.assertFalse(values.get(i).isEmpty(),
                    "Spec '" + labels.get(i) + "' co value rong.");
        }
        System.out.println("[PRO_DETAIL6] Step 5: Tat ca spec-value deu khong rong -> PASSED");
    }

    // ==================== PRO_DETAIL7 ====================

    @Test
    public void PRO_DETAIL7_ChuyenTabTinhNangVaMoTaChiTiet() {
        // Step 1: Mo trang chi tiet SP dau tien
        CatalogPage catalogPage = openCatalog();
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai o trang chi tiet.");
        System.out.println("[PRO_DETAIL7] Step 1: Da mo trang chi tiet");

        // Step 2: Mac dinh tab "Thong so" dang active
        Assert.assertTrue(detailPage.isTabContentActive("thong-so"),
                "Tab 'Thong so' phai active mac dinh.");
        System.out.println("[PRO_DETAIL7] Step 2: Tab 'Thong so' active mac dinh");

        // Step 3: Click tab "Tinh nang"
        detailPage.clickTab("Tính năng");
        System.out.println("[PRO_DETAIL7] Step 3: Click tab 'Tinh nang'");

        // Step 4: #tinh-nang co class active
        Assert.assertTrue(detailPage.isTabContentActive("tinh-nang"),
                "Tab 'Tinh nang' phai active sau khi click.");
        System.out.println("[PRO_DETAIL7] Step 4: #tinh-nang co class active");

        // Step 5: #thong-so khong con class active
        Assert.assertFalse(detailPage.isTabContentActive("thong-so"),
                "Tab 'Thong so' khong con active sau khi chuyen tab.");
        System.out.println("[PRO_DETAIL7] Step 5: #thong-so khong con active");

        // Step 6: Click tab "Mo ta chi tiet"
        detailPage.clickTab("Mô tả chi tiết");
        System.out.println("[PRO_DETAIL7] Step 6: Click tab 'Mo ta chi tiet'");

        // Step 7: #mo-ta co class active
        Assert.assertTrue(detailPage.isTabContentActive("mo-ta"),
                "Tab 'Mo ta chi tiet' phai active sau khi click.");
        System.out.println("[PRO_DETAIL7] Step 7: #mo-ta co class active");

        // Step 8: #tinh-nang khong con class active
        Assert.assertFalse(detailPage.isTabContentActive("tinh-nang"),
                "Tab 'Tinh nang' khong con active sau khi chuyen tab.");
        System.out.println("[PRO_DETAIL7] Step 8: #tinh-nang khong con active -> PASSED");
    }
}
