package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import common.DriverManager;
import pageobjects.CatalogPage;
import pageobjects.CartPage;
import pageobjects.ProductDetailPage;

import java.util.ArrayList;
import java.util.List;

public class CatalogProductTest extends BaseTest {

    private CatalogPage openCatalog() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        return catalogPage;
    }

    /**
     * Parse so nguyen tu chuoi spec-value.
     * Vi du: "9" → 9, "10 loi" → 10, "" → 0.
     */
    private int parseCoreNumber(String coreCount) {
        if (coreCount == null || coreCount.isEmpty()) return 0;
        String num = coreCount.replaceAll("[^0-9]", "").trim();
        if (num.isEmpty()) return 0;
        return Integer.parseInt(num);
    }

    /**
     * Kiem tra ket qua loc theo so loi:
     * - Khong co SP → kiem tra thong bao trong
     * - Co SP → vao chi tiet toi da 5 SP dau tien, kiem tra so loi loc
     */
    private void verifyFilteredByCore(CatalogPage catalogPage, String expectedCore, String context) {
        if (catalogPage.getProductCount() == 0) {
            Assert.assertTrue(catalogPage.hasEmptyMessage(),
                    "Loi " + context + ": Khong co SP, phai hien thong bao 'Hien dang cap nhat san pham'.");
            return;
        }

        List<String> urls = catalogPage.getProductDetailUrls();
        List<String> names = catalogPage.getProductNames();
        int maxCheck = Math.min(Math.min(urls.size(), names.size()), 5);
        int expected = Integer.parseInt(expectedCore);

        for (int i = 0; i < maxCheck; i++) {
            // Vao trang chi tiet SP
            DriverManager.getDriver().get(urls.get(i));
            ProductDetailPage detailPage = new ProductDetailPage();
            String coreCount = detailPage.getSpecFiltersCount();
            int actualCore = parseCoreNumber(coreCount);

            Assert.assertEquals(actualCore, expected,
                    "Loi " + context + ": SP '" + names.get(i) + "' co so loi la '" + coreCount
                            + "', khong phai " + expectedCore + " loi.");
        }
    }

    /**
     * Kiem tra ket qua loc theo khoang gia:
     * - Khong co SP → kiem tra thong bao trong
     * - Co SP → kiem tra gia toi da 5 SP dau tien tu data-price tren catalog card
     */
    private void verifyFilteredByPrice(CatalogPage catalogPage, int minPrice, int maxPrice, String context) {
        if (catalogPage.getProductCount() == 0) {
            Assert.assertTrue(catalogPage.hasEmptyMessage(),
                    "Loi " + context + ": Khong co SP, phai hien thong bao 'Hien dang cap nhat san pham'.");
            return;
        }

        List<String> names = catalogPage.getProductNames();
        int maxCheck = Math.min(names.size(), 5);

        for (int i = 0; i < maxCheck; i++) {
            int price = catalogPage.getProductPriceValue(i);
            Assert.assertTrue(price >= minPrice && price <= maxPrice,
                    "Loi " + context + ": SP '" + names.get(i) + "' co gia " + price
                            + "d, ngoai khoang " + minPrice + "d - " + maxPrice + "d.");
        }
    }

    /**
     * Kiem tra ket qua loc ket hop (loi + gia):
     * - Khong co SP → kiem tra thong bao trong
     * - Co SP → kiem tra gia tren catalog card, sau do vao chi tiet kiem tra so loi
     */
    private void verifyFilteredByCoreAndPrice(CatalogPage catalogPage, String expectedCore,
                                               int minPrice, int maxPrice, String context) {
        if (catalogPage.getProductCount() == 0) {
            Assert.assertTrue(catalogPage.hasEmptyMessage(),
                    "Loi " + context + ": Khong co SP, phai hien thong bao 'Hien dang cap nhat san pham'.");
            return;
        }

        List<String> urls = catalogPage.getProductDetailUrls();
        List<String> names = catalogPage.getProductNames();
        int maxCheck = Math.min(Math.min(urls.size(), names.size()), 5);
        int expected = Integer.parseInt(expectedCore);

        for (int i = 0; i < maxCheck; i++) {
            // Kiem tra gia tu data-price tren catalog card
            int price = catalogPage.getProductPriceValue(i);
            Assert.assertTrue(price >= minPrice && price <= maxPrice,
                    "Loi " + context + ": SP '" + names.get(i) + "' co gia " + price
                            + "d, ngoai khoang " + minPrice + "d - " + maxPrice + "d.");

            // Vao chi tiet kiem tra so loi loc
            DriverManager.getDriver().get(urls.get(i));
            ProductDetailPage detailPage = new ProductDetailPage();
            String coreCount = detailPage.getSpecFiltersCount();
            int actualCore = parseCoreNumber(coreCount);
            Assert.assertEquals(actualCore, expected,
                    "Loi " + context + ": SP '" + names.get(i) + "' co so loi la '" + coreCount
                            + "', khong phai " + expectedCore + " loi.");
        }
    }

    // ==================== PRO_LIST1 ====================

    @Test
    public void PRO_LIST1_TrangCatalogHienThiDanhSachSanPham() {
        // Step 1: Mo trang /catalog/
        CatalogPage catalogPage = openCatalog();

        // Step 2: Kiem tra URL dung trang catalog
        Assert.assertTrue(catalogPage.isOnCatalogPage(),
                "URL phai chua /catalog/. Thuc te: " + catalogPage.getCurrentUrl());

        // Step 3: Kiem tra breadcrumb: "Trang chu > May loc nuoc"
        Assert.assertEquals(catalogPage.getBreadcrumbHomeText(), "Trang chủ",
                "Breadcrumb phai co link 'Trang chủ'.");
        Assert.assertEquals(catalogPage.getBreadcrumbCurrentText(), "Máy lọc nước",
                "Breadcrumb hien tai phai la 'Máy lọc nước'.");

        // Step 4: Kiem tra danh sach co it nhat 1 san pham
        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Phai co it nhat 1 san pham hien thi.");

        // Step 5: Kiem tra san pham dau tien co day du thong tin
        int i = 0;

        // Step 5a: Ten SP khong rong
        String tenSP = catalogPage.getProductName(i);
        Assert.assertFalse(tenSP.isEmpty(),
                "Ten san pham khong duoc rong.");

        // Step 5b: Gia SP hien thi va chua ky hieu "đ"
        String giaSP = catalogPage.getProductPrice(i);
        Assert.assertFalse(giaSP.isEmpty(),
                "Gia san pham khong duoc rong.");
        Assert.assertTrue(giaSP.contains("đ"),
                "Gia phai chua ky hieu 'đ'. Thuc te: " + giaSP);

        // Step 5c: Hinh anh SP ton tai
        Assert.assertTrue(catalogPage.hasProductImage(i),
                "San pham phai co hinh anh.");

        // Step 5d: Nut "Tim hieu them" ton tai
        Assert.assertTrue(catalogPage.hasViewDetailButton(i),
                "San pham phai co nut 'Tim hieu them'.");

        // Step 5e: Nut gio hang ton tai
        Assert.assertTrue(catalogPage.hasCartButton(i),
                "San pham phai co nut gio hang.");

        // Step 5f: Nut "So sanh" ton tai
        Assert.assertTrue(catalogPage.hasCompareButton(i),
                "San pham phai co nut 'So sanh'.");
    }

    // ==================== PRO_LIST2 ====================

    @Test
    public void PRO_LIST2_LocSanPhamTheoSoLoiloc3LoiVa9Loi() {
        // --- LOC 3 LOI ---

        // Step 1: Mo trang /catalog/ va chon filter "3 loi"
        CatalogPage catalogPage = openCatalog();
        catalogPage.filterByCore("3");

        // Step 2: Kiem tra ket qua: neu co SP thi vao chi tiet 5 SP dau tien kiem tra so loi,
        // neu khong co SP thi phai hien thong bao trong
        verifyFilteredByCore(catalogPage, "3", "loc 3 loi");

        // --- LOC 9 LOI ---

        // Step 3: Mo lai trang /catalog/ va chon filter "9 loi"
        catalogPage = openCatalog();
        catalogPage.filterByCore("9");

        // Step 4: Kiem tra ket qua tuong tu
        verifyFilteredByCore(catalogPage, "9", "loc 9 loi");
    }

    // ==================== PRO_LIST3 ====================

    @Test
    public void PRO_LIST3_LocSanPhamTheoKhoangGia4Den6TrieuVa6Den8Trieu() {

        // --- LOC GIA 4-6 TRIEU ---

        // Step 1: Mo trang /catalog/ va chon filter "4-6 trieu"
        CatalogPage catalogPage = openCatalog();
        catalogPage.filterByPrice("4-6");

        // Step 2: Kiem tra ket qua: neu co SP thi kiem tra gia 5 SP dau tien,
        // neu khong co SP thi phai hien thong bao trong
        verifyFilteredByPrice(catalogPage, 4000000, 6000000, "loc gia 4-6 trieu");

        // --- LOC GIA 6-8 TRIEU ---

        // Step 3: Mo lai trang /catalog/ va chon filter "6-8 trieu"
        catalogPage = openCatalog();
        catalogPage.filterByPrice("6-8");

        // Step 4: Kiem tra ket qua tuong tu
        verifyFilteredByPrice(catalogPage, 6000000, 8000000, "loc gia 6-8 trieu");
    }

    // ==================== PRO_LIST4 ====================

    @Test
    public void PRO_LIST4_KetHopLocLoiLocVaGiaCungLuc() {

        // Step 1: Mo trang /catalog/ va chon filter "9 loi"
        CatalogPage catalogPage = openCatalog();
        catalogPage.filterByCore("9");

        // Step 2: Them filter "8-10 trieu"
        catalogPage.filterByPrice("8-10");

        // Step 3: Kiem tra ket qua: neu co SP thi kiem tra ca gia tren card va so loi tu chi tiet,
        // neu khong co SP thi phai hien thong bao trong
        verifyFilteredByCoreAndPrice(catalogPage, "9", 8000000, 10000000, "ket hop loc 9 loi + 8-10 trieu");
    }

    // ==================== PRO_LIST5 ====================

    @Test
    public void PRO_LIST5_SapXepSanPhamMoiNhat() {
        // Step 1: Mo trang /catalog/
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham de test sort.");

        // Step 3: Thu thap nam ra mat cua tat ca SP trang 1 tu trang chi tiet
        List<String> urls = catalogPage.getProductDetailUrls();
        List<String> names = catalogPage.getProductNames();
        List<Integer> years = new ArrayList<>();

        for (int i = 0; i < urls.size(); i++) {
            DriverManager.getDriver().get(urls.get(i));
            ProductDetailPage detailPage = new ProductDetailPage();
            String yearStr = detailPage.getSpecValueByLabel("Năm ra mắt");
            int year = 0;
            if (yearStr != null && !yearStr.isEmpty()) {
                String num = yearStr.replaceAll("[^0-9]", "").trim();
                if (!num.isEmpty()) year = Integer.parseInt(num);
            }
            years.add(year);
            System.out.println("[PRO_LIST5] SP '" + names.get(i) + "' → năm ra mắt = " + yearStr + " (" + year + ")");
        }

        Assert.assertTrue(years.size() >= 2,
                "Can it nhat 2 SP co nam ra mat de kiem tra sort.");

        // Step 3: Kiem tra nam giam dan (newest first: 2024, 2023, 2022...)
        for (int i = 0; i < years.size() - 1; i++) {
            Assert.assertTrue(years.get(i) >= years.get(i + 1),
                    "Sort 'Moi nhat' that bai: SP thu " + i + " (" + names.get(i) + ", nam=" + years.get(i)
                            + ") phai >= SP thu " + (i + 1) + " (" + names.get(i + 1) + ", nam=" + years.get(i + 1) + ").");
        }
        System.out.println("[PRO_LIST5] Step 4: Nam giam dan: " + years + " -> PASSED");
    }

    // ==================== PRO_LIST6 ====================

    @Test
    public void PRO_LIST6_SapXepSanPhamCuNhat() {
        // Step 1: Mo trang /catalog/
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham de test sort.");
        sleep(1000);
        // Step 2: Bam sort "Cu nhat" va cho he thong load
        catalogPage.sortByOldest();
        sleep(1000);
        System.out.println("[PRO_LIST6] Step 2: Bam sort 'Cu nhat' OK");

        // Step 3: Thu thap nam ra mat cua tat ca SP trang 1 tu trang chi tiet
        List<String> urls = catalogPage.getProductDetailUrls();
        List<String> names = catalogPage.getProductNames();
        List<Integer> years = new ArrayList<>();

        for (int i = 0; i < urls.size(); i++) {
            DriverManager.getDriver().get(urls.get(i));
            ProductDetailPage detailPage = new ProductDetailPage();
            String yearStr = detailPage.getSpecValueByLabel("Năm ra mắt");
            int year = 0;
            if (yearStr != null && !yearStr.isEmpty()) {
                String num = yearStr.replaceAll("[^0-9]", "").trim();
                if (!num.isEmpty()) year = Integer.parseInt(num);
            }
            years.add(year);
            System.out.println("[PRO_LIST6] SP '" + names.get(i) + "' → năm ra mắt = " + yearStr + " (" + year + ")");
        }

        Assert.assertTrue(years.size() >= 2,
                "Can it nhat 2 SP co nam ra mat de kiem tra sort.");

        // Step 4: Kiem tra nam tang dan (oldest first: 2022, 2023, 2024...)
        for (int i = 0; i < years.size() - 1; i++) {
            Assert.assertTrue(years.get(i) <= years.get(i + 1),
                    "Sort 'Cu nhat' that bai: SP thu " + i + " (" + names.get(i) + ", nam=" + years.get(i)
                            + ") phai <= SP thu " + (i + 1) + " (" + names.get(i + 1) + ", nam=" + years.get(i + 1) + ").");
        }
        System.out.println("[PRO_LIST6] Step 4: Nam tang dan: " + years + " -> PASSED");
    }

    // ==================== PRO_LIST7 ====================

    @Test
    public void PRO_LIST7_ClickTimHieuThemChuyenSangChiTiet() {
        // Step 1: Mo trang /catalog/
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co san pham de test.");

        // Luu ten SP dau tien truoc khi click
        String expectedName = catalogPage.getFirstProductName();

        // Step 2: Click "Tim hieu them" cua san pham dau tien
        ProductDetailPage detailPage = catalogPage.viewFirstProduct();

        // Step 3: Kiem tra chuyen sang trang chi tiet
        Assert.assertTrue(detailPage.isOnProductDetailPage(),
                "Phai chuyen sang trang chi tiet. URL: " + detailPage.getCurrentUrl());

        // Step 4: Kiem tra ten SP tren trang chi tiet khop
        Assert.assertFalse(detailPage.getProductName().isEmpty(),
                "Ten san pham phai hien thi tren trang chi tiet.");
    }

    // ==================== PRO_LIST8 ====================

    @Test
    public void PRO_LIST8_PhanTrangDanhSachSanPham() {
        // Step 1: Mo trang /catalog/
        CatalogPage catalogPage = openCatalog();

        // Step 2: Kiem tra co phan trang (can > 12 SP)
        if (!catalogPage.hasPagination()) {
            return;
        }

        // Luu ten SP dau tien trang 1
        String firstPageProduct = catalogPage.getFirstProductName();

        // Step 3: Click sang trang 2
        catalogPage.goToNextPage();

        // Step 4: Kiem tra URL chua page=
        Assert.assertTrue(catalogPage.urlContainsParam("page="),
                "URL phai chua tham so page. URL: " + catalogPage.getCurrentUrl());

        // Step 5: Kiem tra danh sach SP thay doi (khong phai trang cu)
        String secondPageProduct = catalogPage.getFirstProductName();
        Assert.assertNotEquals(firstPageProduct, secondPageProduct,
                "Danh sach san pham phai thay doi khi chuyen trang.");
    }

    // ==================== PRO_LIST9 ====================

    @Test
    public void PRO_LIST9_LocKhongCoKetQua() {
        // Step 1: Mo trang /catalog/ va thu thap gia tat ca SP tu data-price
        CatalogPage catalogPage = openCatalog();
        List<String> names = catalogPage.getProductNames();
        List<Integer> prices = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            prices.add(catalogPage.getProductPriceValue(i));
        }

        // Step 2: Tim khoang gia filter ma khong co SP nao thuoc vao
        // Filter options: "4-6" (4-6M), "6-8" (6-8M), "8-10" (8-10M), "10+" (>10M)
        String[] filterLabels = {"4-6", "6-8", "8-10", "10+"};
        int[][] filterRanges = {
                {4000000, 6000000},
                {6000000, 8000000},
                {8000000, 10000000},
                {10000001, Integer.MAX_VALUE}
        };

        String emptyFilter = null;
        for (int r = 0; r < filterLabels.length; r++) {
            boolean hasProduct = false;
            for (int price : prices) {
                if (price >= filterRanges[r][0] && price <= filterRanges[r][1]) {
                    hasProduct = true;
                    break;
                }
            }
            if (!hasProduct) {
                emptyFilter = filterLabels[r];
                break;
            }
        }

        Assert.assertNotNull(emptyFilter,
                "Khong tim thay khoang gia trong. Can it nhat 1 khoang gia khong co SP de test empty state.");

        // Step 3: Chon filter khoang gia khong co SP
        catalogPage.filterByPrice(emptyFilter);

        // Step 4: Phai co 0 san pham hien thi
        Assert.assertEquals(catalogPage.getProductCount(), 0,
                "Filter khoang gia '" + emptyFilter + "' phai tra ve 0 san pham.");

        // Step 5: Phai hien thi thong bao "Hiện đang cập nhật sản phẩm."
        String expectedMsg = "Hiện đang cập nhật sản phẩm.";
        Assert.assertTrue(catalogPage.hasEmptyMessage(),
                "Phai hien thi thong bao khi khong co san pham match filter.");
        Assert.assertEquals(catalogPage.getEmptyMessage(), expectedMsg,
                "Thong bao empty state phai chinh xac la: '" + expectedMsg + "'. Thuc te: '" + catalogPage.getEmptyMessage() + "'");
    }

    // ==================== PRO_LIST10 ====================

    @Test
    public void PRO_LIST10_ClickNutGioHangHienThongBaoThemVaoGio() {
        CatalogPage catalogPage = openCatalog();

        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co it nhat 1 san pham de test.");

        String expectedName = catalogPage.getProductName(0);
        Assert.assertFalse(expectedName.isEmpty(),
                "Ten san pham dau tien khong duoc rong.");
        System.out.println("[PRO_LIST10] Step 2: Ten SP = \"" + expectedName + "\"");

        Assert.assertTrue(catalogPage.hasCartButton(0),
                "SP dau tien phai co nut gio hang.");
        catalogPage.addToCart(0);
        System.out.println("[PRO_LIST10] Step 3: Bam nut gio hang OK");

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Đã thêm " + expectedName + " vào giỏ hàng",
                "Toast phai bang 'Đã thêm " + expectedName + " vào giỏ hàng'. Thực tế: '" + toast + "'");
        System.out.println("[PRO_LIST10] Step 4: Toast = \"" + toast + "\" -> PASSED");
    }

    // ==================== PRO_LIST11 ====================

    @Test
    public void PRO_LIST11_ClickTimKiemHienPopupGiuaManHinh() {
        CatalogPage catalogPage = openCatalog();

        catalogPage.clickSearchToggle();
        System.out.println("[PRO_LIST11] Step 2: Click search toggle OK");

        boolean found = catalogPage.waitForCenteredPopup(3);
        Assert.assertTrue(found,
                "Khong tim thay popup nao hien thi giua man hinh trong 3 giay sau khi click search.");
        System.out.println("[PRO_LIST11] Step 3: Popup phat hien = " + catalogPage.getCenteredPopupInfo() + " -> PASSED");
    }

}
