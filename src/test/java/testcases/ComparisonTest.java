package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.CatalogPage;
import pageobjects.CartPage;
import pageobjects.ComparisonPage;

import java.util.ArrayList;
import java.util.List;

public class ComparisonTest extends BaseTest {

    private ComparisonPage openComparisonPageWith2Products() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        sleep(1000);

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham tren catalog de test so sanh.");

        catalogPage.clearCompareItems();
        sleep(500);

        catalogPage.addToCompare(0);
        sleep(4500);

        catalogPage.addToCompare(1);

        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Compare bar phai active sau khi them 2 SP.");
        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 2,
                "Compare bar phai co 2 thumbnail.");
        Assert.assertEquals(catalogPage.getCompareBtnOpacity(), "1",
                "Nut 'So sanh ngay' phai enabled (opacity=1).");

        sleep(4500);

        ComparisonPage comparisonPage = catalogPage.clickCompareNow();
        sleep(1500);

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Phai o trang so sanh. URL: " + comparisonPage.getCurrentUrl());

        return comparisonPage;
    }

    // ==================== PRO_COM1 ====================

    @Test
    public void PRO_COM1_ThemSanPhamVaoDanhSachSoSanh() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();

        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co it nhat 1 san pham de test so sanh.");

        catalogPage.clearCompareItems();

        String expectedId = catalogPage.getProductId(0);
        Assert.assertFalse(expectedId.isEmpty(),
                "SP dau tien phai co data-id.");

        catalogPage.addToCompare(0);

        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Thanh so sanh phai hien thi (active) sau khi bam So sanh.");

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Đã thêm sản phẩm vào danh sách so sánh",
                "Toast phai bang 'Đã thêm sản phẩm vào danh sách so sánh'. Thực tế: '" + toast + "'");

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 1,
                "Thanh so sanh phai co 1 thumbnail san pham.");
        Assert.assertEquals(catalogPage.getCompareBarItemId(0), expectedId,
                "Thumbnail phai la SP da chon (data-id khop).");

        Assert.assertTrue(catalogPage.getCompareCountLabel().contains("1"),
                "Label phai hien 'Da chon 1 san pham'. Thuc te: '" + catalogPage.getCompareCountLabel() + "'");

        Assert.assertEquals(catalogPage.getCompareBtnOpacity(), "0.5",
                "Nut 'So sanh ngay' phai bi vo hoa khi chi co 1 SP (opacity=0.5). Thuc te: " + catalogPage.getCompareBtnOpacity());
    }

    // ==================== PRO_COM2 ====================

    @Test
    public void PRO_COM2_ThemSPDaCoTrongDanhSachCanhBaoTrung() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();

        Assert.assertTrue(catalogPage.getProductCount() > 0,
                "Can co it nhat 1 san pham de test.");

        catalogPage.clearCompareItems();
        catalogPage.addToCompare(0);

        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Thanh so sanh phai hien thi sau khi them SP dau tien.");

        int countBefore = catalogPage.getCompareBarItemCount();

        sleep(4500);

        catalogPage.addToCompare(0);

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Sản phẩm này đã có trong danh sách so sánh!",
                "Toast phai bang 'Sản phẩm này đã có trong danh sách so sánh!'. Thuc te: '" + toast + "'");

        int countAfter = catalogPage.getCompareBarItemCount();
        Assert.assertEquals(countAfter, countBefore,
                "So luong SP trong thanh khong duoc tang khi them SP trung. Thuc te: " + countAfter);
    }

    // ==================== PRO_COM3 ====================

    @Test
    public void PRO_COM3_ThemSPThu2NutSoSanhNgayDuocKichHoat() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can co it nhat 2 san pham de test.");

        catalogPage.clearCompareItems();
        String firstId = catalogPage.getProductId(0);
        String secondId = catalogPage.getProductId(1);

        catalogPage.addToCompare(0);

        sleep(4500);

        catalogPage.addToCompare(1);

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Đã thêm sản phẩm vào danh sách so sánh",
                "Toast phai bang 'Đã thêm sản phẩm vào danh sách so sánh'. Thực tế: '" + toast + "'");

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 2,
                "Thanh so sanh phai co 2 thumbnail.");
        Assert.assertEquals(catalogPage.getCompareBarEmptySlotCount(), 1,
                "Thanh so sanh phai co 1 slot trong (max 3).");

        Assert.assertTrue(catalogPage.getCompareCountLabel().contains("2"),
                "Label phai hien 'Da chon 2 san pham'. Thuc te: '" + catalogPage.getCompareCountLabel() + "'");

        Assert.assertEquals(catalogPage.getCompareBtnOpacity(), "1",
                "Nut 'So sanh ngay' phai duoc kich hoat khi co 2 SP (opacity=1). Thuc te: " + catalogPage.getCompareBtnOpacity());
    }

    // ==================== PRO_COM4 ====================

    @Test
    public void PRO_COM4_Du3SPVaCanhBaoKhiThemSPThu4() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();

        Assert.assertTrue(catalogPage.getProductCount() >= 4,
                "Can co it nhat 4 san pham de test.");

        catalogPage.clearCompareItems();

        catalogPage.addToCompare(0);
        sleep(4500);

        catalogPage.addToCompare(1);
        sleep(4500);

        catalogPage.addToCompare(2);

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 3,
                "Thanh so sanh phai co 3 thumbnail.");
        Assert.assertEquals(catalogPage.getCompareBarEmptySlotCount(), 0,
                "Khong con slot trong khi da du 3 SP.");

        Assert.assertTrue(catalogPage.getCompareCountLabel().contains("3"),
                "Label phai hien 'Da chon 3 san pham'. Thuc te: '" + catalogPage.getCompareCountLabel() + "'");

        sleep(4500);

        catalogPage.addToCompare(3);

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Bạn chỉ có thể so sánh tối đa 3 sản phẩm!",
                "Toast phai bang 'Bạn chỉ có thể so sánh tối đa 3 sản phẩm!'. Thực tế: '" + toast + "'");

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 3,
                "So luong SP trong thanh khong duoc tang qua 3. Thuc te: " + catalogPage.getCompareBarItemCount());
    }

    // ==================== PRO_COM5 ====================

    @Test
    public void PRO_COM5_XoaTatCaThanhSoSanhBienMat() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can co it nhat 2 san pham de test.");

        catalogPage.clearCompareItems();

        catalogPage.addToCompare(0);
        sleep(4500);

        catalogPage.addToCompare(1);

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 2,
                "Phai co 2 SP truoc khi test xoa.");
        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Thanh so sanh phai dang hien thi.");

        sleep(4500);

        catalogPage.clickClearAll();

        String toast = catalogPage.getToastMessage();
        Assert.assertEquals(toast, "Đã xóa danh sách so sánh",
                "Toast phai bang 'Đã xóa danh sách so sánh'. Thực tế: '" + toast + "'");

        Assert.assertFalse(catalogPage.isCompareBarActive(),
                "Thanh so sanh phai an sau khi xoa tat ca.");

        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 0,
                "Khong con thumbnail SP nao trong thanh. Thuc te: " + catalogPage.getCompareBarItemCount());

        Assert.assertEquals(catalogPage.getCompareItemsFromStorage(), "[]",
                "localStorage.compareItems phai rong. Thuc te: " + catalogPage.getCompareItemsFromStorage());
    }

    // ==================== PRO_COM6 ====================

    @Test
    public void PRO_COM6_DieuHuongDenTrangSoSanhSanPham() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        sleep(1000);

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham de test.");

        catalogPage.clearCompareItems();
        sleep(500);

        catalogPage.addToCompare(0);
        sleep(500);
        String toast1 = catalogPage.getToastMessage();
        Assert.assertEquals(toast1, "Đã thêm sản phẩm vào danh sách so sánh",
                "Toast 1 phải bằng 'Đã thêm sản phẩm vào danh sách so sánh'. Thực tế: '" + toast1 + "'");
        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Compare bar phai active sau khi them SP1.");
        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 1,
                "Compare bar phai co 1 thumbnail.");
        Assert.assertTrue(catalogPage.getCompareCountLabel().contains("1"),
                "Label phai chua '1 san pham'. Thuc te: '" + catalogPage.getCompareCountLabel() + "'");

        sleep(4500);

        catalogPage.addToCompare(1);
        sleep(500);
        String toast2 = catalogPage.getToastMessage();
        Assert.assertEquals(toast2, "Đã thêm sản phẩm vào danh sách so sánh",
                "Toast 2 phải bằng 'Đã thêm sản phẩm vào danh sách so sánh'. Thực tế: '" + toast2 + "'");
        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 2,
                "Compare bar phai co 2 thumbnail.");
        Assert.assertTrue(catalogPage.getCompareCountLabel().contains("2"),
                "Label phai chua '2 san pham'. Thuc te: '" + catalogPage.getCompareCountLabel() + "'");
        Assert.assertEquals(catalogPage.getCompareBtnOpacity(), "1",
                "Nut 'So sanh ngay' phai enabled (opacity=1).");

        sleep(4500);

        ComparisonPage comparisonPage = catalogPage.clickCompareNow();
        sleep(1500);

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "URL phai chua /comparison/. Thuc te: " + comparisonPage.getCurrentUrl());

        Assert.assertEquals(comparisonPage.getPageTitle(), "So sánh sản phẩm",
                "H1 phai la 'So sanh san pham'. Thuc te: '" + comparisonPage.getPageTitle() + "'");

        Assert.assertEquals(comparisonPage.getBreadcrumbHomeText(), "Trang chủ",
                "Breadcrumb link 1 phai la 'Trang chu'.");
        Assert.assertEquals(comparisonPage.getBreadcrumbProductLinkText(), "Sản phẩm",
                "Breadcrumb link 2 phai la 'San pham'.");
        Assert.assertEquals(comparisonPage.getBreadcrumbCurrentText(), "So sánh sản phẩm",
                "Breadcrumb current phai la 'So sanh san pham'.");

        int productCount = comparisonPage.getActualProductCount();
        Assert.assertTrue(productCount >= 2,
                "Bang so sanh phai co it nhat 2 SP. Thuc te: " + productCount);

        for (int i = 0; i < productCount; i++) {
            String name = comparisonPage.getProductName(i);
            Assert.assertFalse(name.isEmpty(),
                    "SP thu " + i + " phai co ten.");

            Assert.assertTrue(comparisonPage.hasProductImage(i),
                    "SP '" + name + "' phai co hinh anh.");

            String price = comparisonPage.getProductPrice(i);
            Assert.assertFalse(price.isEmpty(),
                    "SP '" + name + "' phai co gia.");
            Assert.assertTrue(price.contains("đ"),
                    "Gia SP '" + name + "' phai chua 'd'. Thuc te: '" + price + "'");
        }
    }

    // ==================== PRO_COM7 ====================

    @Test
    public void PRO_COM7_NutThayDoiMoModalVaThayTheSanPham() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP truoc khi test.");

        String oldName = comparisonPage.getProductName(0);
        Assert.assertFalse(oldName.isEmpty(), "Ten SP dau tien khong duoc rong.");

        comparisonPage.clickChangeButton(0);

        Assert.assertTrue(comparisonPage.isModalActive(),
                "Modal #selectionModal phai hien thi (class active).");

        String modalHeader = comparisonPage.getModalHeader();
        Assert.assertEquals(modalHeader, "CHỌN SẢN PHẨM SO SÁNH",
                "Modal header phai bang 'CHỌN SẢN PHẨM SO SÁNH'. Thuc te: '" + modalHeader + "'");

        int modalCount = comparisonPage.getModalProductCount();
        Assert.assertTrue(modalCount >= 1,
                "Modal phai co it nhat 1 SP de chon. Thuc te: " + modalCount);

        String newName = comparisonPage.getModalProductName(0);
        Assert.assertFalse(newName.isEmpty(), "Ten SP trong modal khong duoc rong.");
        Assert.assertNotEquals(newName, oldName,
                "SP trong modal phai khac SP hien tai. Modal: '" + newName + "' vs Old: '" + oldName + "'");

        comparisonPage.clickModalProduct(0);
        comparisonPage.waitForPageReady();

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Van phai o trang so sanh sau khi reload. URL: " + comparisonPage.getCurrentUrl());

        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh van phai co 2 SP sau khi thay the.");

        String currentFirstName = comparisonPage.getProductName(0);
        Assert.assertNotEquals(currentFirstName, oldName,
                "SP dau tien phai da thay doi. Cu: '" + oldName + "', Moi: '" + currentFirstName + "'");
        Assert.assertEquals(currentFirstName, newName,
                "SP dau tien phai la SP moi chon. Ky vong: '" + newName + "', Thuc te: '" + currentFirstName + "'");

        Assert.assertTrue(comparisonPage.hasProductImage(0),
                "SP moi phai co hinh anh.");
        Assert.assertFalse(comparisonPage.getProductPrice(0).isEmpty(),
                "SP moi phai co gia.");
        Assert.assertTrue(comparisonPage.hasBuyNowButton(0),
                "SP moi phai co nut 'MUA NGAY'.");
        Assert.assertTrue(comparisonPage.hasChangeButton(0),
                "SP moi phai co nut 'Thay doi'.");
        Assert.assertTrue(comparisonPage.hasRemoveButton(0),
                "SP moi phai co nut X.");
    }

    // ==================== PRO_COM8 ====================

    @Test
    public void PRO_COM8_NutThemSanPhamMoModalVaThemVaoSoSanh() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP truoc khi test.");

        Assert.assertTrue(comparisonPage.hasAddProductSlot(),
                "Phai co slot 'Them san pham' khi chi co 2 SP.");
        int slotCount = comparisonPage.getAddProductSlotCount();
        Assert.assertEquals(slotCount, 1,
                "Phai co dung 1 slot 'Them san pham'. Thuc te: " + slotCount);

        comparisonPage.clickAddProductSlot();

        Assert.assertTrue(comparisonPage.isModalActive(),
                "Modal #selectionModal phai hien thi (class active).");

        String modalHeader = comparisonPage.getModalHeader();
        Assert.assertEquals(modalHeader, "CHỌN SẢN PHẨM SO SÁNH",
                "Modal header phai bằng 'CHỌN SẢN PHẨM SO SÁNH'. Thực tế: '" + modalHeader + "'");

        int modalCount = comparisonPage.getModalProductCount();
        Assert.assertTrue(modalCount >= 1,
                "Modal phai co it nhat 1 SP de chon. Thuc te: " + modalCount);

        String addName = comparisonPage.getModalProductName(0);
        Assert.assertFalse(addName.isEmpty(), "Ten SP trong modal khong duoc rong.");

        comparisonPage.clickModalProduct(0);
        comparisonPage.waitForPageReady();

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Van phai o trang so sanh. URL: " + comparisonPage.getCurrentUrl());

        Assert.assertEquals(comparisonPage.getActualProductCount(), 3,
                "Bang so sanh phai co 3 SP sau khi them.");

        boolean foundAdded = false;
        for (int i = 0; i < 3; i++) {
            if (comparisonPage.getProductName(i).equals(addName)) {
                foundAdded = true;
                break;
            }
        }
        Assert.assertTrue(foundAdded,
                "SP '" + addName + "' phai co mat trong bang so sanh.");

        Assert.assertFalse(comparisonPage.hasAddProductSlot(),
                "Khong con slot 'Them san pham' khi da du 3 SP.");

        for (int i = 0; i < 3; i++) {
            Assert.assertTrue(comparisonPage.hasBuyNowButton(i),
                    "SP thu " + i + " phai co nut 'MUA NGAY'.");
            Assert.assertTrue(comparisonPage.hasChangeButton(i),
                    "SP thu " + i + " phai co nut 'Thay doi'.");
            Assert.assertTrue(comparisonPage.hasRemoveButton(i),
                    "SP thu " + i + " phai co nut X.");
        }
    }

    // ==================== PRO_COM9 ====================

    @Test
    public void PRO_COM9_BangSoSanhDayDu7ThongSoKyThuat() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP.");

        List<String> specNames = comparisonPage.getAllSpecNames();
        Assert.assertTrue(specNames.size() > 0,
                "Phai co it nhat 1 spec-name trong bang.");

        Assert.assertEquals(specNames.size(), 7,
                "Bang so sanh phai co dung 7 hang thong so. Thuc te: " + specNames.size());

        String[] expectedSpecs = {
                "Công nghệ lọc",
                "Công suất lọc",
                "Số lõi lọc",
                "Dung tích bình chứa",
                "Kích thước",
                "Khối lượng",
                "Bảo hành"
        };

        List<String> missingSpecs = new ArrayList<>();
        for (int i = 0; i < expectedSpecs.length; i++) {
            if (!specNames.get(i).equals(expectedSpecs[i])) {
                missingSpecs.add("Hang " + i + ": ky vong '" + expectedSpecs[i] + "', thuc te '" + specNames.get(i) + "'");
            }
        }
        Assert.assertTrue(missingSpecs.isEmpty(),
                "Spec-name sai thu tu hoac thieu: " + missingSpecs);

        for (int p = 0; p < 2; p++) {
            List<String> values = comparisonPage.getSpecValuesForProduct(p);
            Assert.assertEquals(values.size(), 7,
                    "SP thu " + p + " phai co 7 spec-value. Thuc te: " + values.size());
            for (int v = 0; v < values.size(); v++) {
                Assert.assertFalse(values.get(v).isEmpty(),
                        "SP thu " + p + ", spec '" + specNames.get(v) + "' co value rong.");
                Assert.assertNotEquals(values.get(v), "-",
                        "SP thu " + p + ", spec '" + specNames.get(v) + "' co value '-'.");
            }
        }
    }

    // ==================== PRO_COM10 ====================

    @Test
    public void PRO_COM10_XoaSanPhamKhoiBangSoSanhBangNutX() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP truoc khi test.");

        String name1 = comparisonPage.getProductName(0);
        String name2 = comparisonPage.getProductName(1);
        Assert.assertFalse(name1.isEmpty(), "Ten SP1 khong duoc rong.");
        Assert.assertFalse(name2.isEmpty(), "Ten SP2 khong duoc rong.");

        int removeCount = comparisonPage.getRemoveButtonCount();
        Assert.assertEquals(removeCount, 2,
                "Phai co 2 nut X. Thuc te: " + removeCount);

        comparisonPage.clickRemoveButton(0);
        comparisonPage.waitForPageReady();

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Van phai o trang so sanh. URL: " + comparisonPage.getCurrentUrl());

        int remainingCount = comparisonPage.getActualProductCount();
        Assert.assertEquals(remainingCount, 1,
                "Bang chi con 1 SP sau khi xoa. Thuc te: " + remainingCount);

        String remainingName = comparisonPage.getProductName(0);
        Assert.assertEquals(remainingName, name2,
                "SP con lai phai la SP2. Ky vong: '" + name2 + "', Thuc te: '" + remainingName + "'");

        String url = comparisonPage.getCurrentUrl();
        Assert.assertTrue(url.contains("id="),
                "URL phai chua tham so id. URL: " + url);

        Assert.assertTrue(comparisonPage.hasAddProductSlot(),
                "Phai xuat hien slot 'Them san pham' moi (chi con 1 SP < 3).");
    }

    // ==================== PRO_COM11 ====================

    @Test
    public void PRO_COM11_ThongTinSPTrangSoSanhKhopVoiCatalog() {
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        sleep(1000);

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham de test.");

        catalogPage.clearCompareItems();
        sleep(500);

        String catName0 = catalogPage.getProductName(0);
        String catName1 = catalogPage.getProductName(1);
        String catPrice0 = catalogPage.getProductPrice(0);
        String catPrice1 = catalogPage.getProductPrice(1);

        catalogPage.addToCompare(0);
        sleep(4500);
        catalogPage.addToCompare(1);
        sleep(4500);

        ComparisonPage comparisonPage = catalogPage.clickCompareNow();
        sleep(1500);

        int count = comparisonPage.getActualProductCount();
        Assert.assertTrue(count >= 2, "Bang so sanh phai co it nhat 2 SP.");

        boolean found0 = false, found1 = false;
        for (int i = 0; i < count; i++) {
            String name = comparisonPage.getProductName(i);
            if (name.equals(catName0)) found0 = true;
            if (name.equals(catName1)) found1 = true;
        }
        Assert.assertTrue(found0, "SP '" + catName0 + "' phai co mat trong bang so sanh.");
        Assert.assertTrue(found1, "SP '" + catName1 + "' phai co mat trong bang so sanh.");

        for (int i = 0; i < count; i++) {
            Assert.assertTrue(comparisonPage.hasProductImage(i),
                    "SP thu " + i + " phai co hinh anh.");
            Assert.assertTrue(comparisonPage.hasBuyNowButton(i),
                    "SP thu " + i + " phai co nut MUA NGAY.");
            Assert.assertTrue(comparisonPage.hasChangeButton(i),
                    "SP thu " + i + " phai co nut Thay doi.");
            Assert.assertTrue(comparisonPage.hasRemoveButton(i),
                    "SP thu " + i + " phai co nut X.");
        }
    }

    // ==================== PRO_COM12 ====================

    @Test
    public void PRO_COM12_XoaHetTatCaSPKhoiBangSoSanh() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP truoc khi test.");

        comparisonPage.clickRemoveButton(0);
        comparisonPage.waitForPageReady();

        comparisonPage.clickRemoveButton(0);
        comparisonPage.waitForPageReady();

        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Van phai o trang so sanh. URL: " + comparisonPage.getCurrentUrl());

        Assert.assertEquals(comparisonPage.getActualProductCount(), 0,
                "Bang so sanh phai khong con SP nao.");

        Assert.assertTrue(comparisonPage.areAllSpecValuesEmpty(),
                "Tat ca spec-value phai rong khi khong co SP.");
    }

    // ==================== PRO_COM13 ====================

    @Test
    public void PRO_COM13_ModalKhongHienThiSPDaCoTrongBang() {
        ComparisonPage comparisonPage = openComparisonPageWith2Products();
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP truoc khi test.");

        String sp1 = comparisonPage.getProductName(0);
        String sp2 = comparisonPage.getProductName(1);

        comparisonPage.clickChangeButton(0);
        Assert.assertTrue(comparisonPage.isModalActive(), "Modal phai active sau khi click Thay doi.");

        List<String> modalNames1 = comparisonPage.getAllModalProductNames();
        for (String modalName : modalNames1) {
            Assert.assertNotEquals(modalName, sp1,
                    "Modal (Thay doi) khong duoc chua SP1 '" + sp1 + "'.");
            Assert.assertNotEquals(modalName, sp2,
                    "Modal (Thay doi) khong duoc chua SP2 '" + sp2 + "'.");
        }

        comparisonPage.closeModal();
        sleep(500);
        Assert.assertFalse(comparisonPage.isModalActive(), "Modal phai da dong.");

        comparisonPage.clickAddProductSlot();
        Assert.assertTrue(comparisonPage.isModalActive(), "Modal phai active sau khi click Them SP.");

        List<String> modalNames2 = comparisonPage.getAllModalProductNames();
        for (String modalName : modalNames2) {
            Assert.assertNotEquals(modalName, sp1,
                    "Modal (Them SP) khong duoc chua SP1 '" + sp1 + "'.");
            Assert.assertNotEquals(modalName, sp2,
                    "Modal (Them SP) khong duoc chua SP2 '" + sp2 + "'.");
        }

        comparisonPage.closeModal();
    }

    // ==================== PRO_COM14 ====================

    @Test
    public void PRO_COM14_ClickMuaNgayTuBangSoSanh() {
        // Step 1: Vao trang danh sach san pham, lay ten 2 SP dau tien
        CatalogPage catalogPage = new CatalogPage();
        catalogPage.open();
        sleep(1000);

        Assert.assertTrue(catalogPage.getProductCount() >= 2,
                "Can it nhat 2 san pham de test.");
        String sp1Name = catalogPage.getProductName(0);
        String sp2Name = catalogPage.getProductName(1);
        Assert.assertFalse(sp1Name.isEmpty(), "Ten SP1 khong duoc rong.");
        Assert.assertFalse(sp2Name.isEmpty(), "Ten SP2 khong duoc rong.");

        // Step 2: Vao gio hang, ghi nhan so luong hien tai cua tung SP
        CartPage cartPage = new CartPage();
        cartPage.open();
        int qtyBefore1 = cartPage.getItemQuantityByName(sp1Name);
        int qtyBefore2 = cartPage.getItemQuantityByName(sp2Name);

        // Step 3: So sanh 2 san pham do
        catalogPage = new CatalogPage();
        catalogPage.open();
        sleep(1000);

        catalogPage.clearCompareItems();
        sleep(500);
        catalogPage.addToCompare(0);
        sleep(4500);
        catalogPage.addToCompare(1);
        sleep(4500);

        Assert.assertTrue(catalogPage.isCompareBarActive(),
                "Thanh so sanh phai active sau khi them 2 SP.");
        Assert.assertEquals(catalogPage.getCompareBarItemCount(), 2,
                "Thanh so sanh phai co 2 thumbnail.");
        Assert.assertEquals(catalogPage.getCompareBtnOpacity(), "1",
                "Nut 'So sanh ngay' phai enabled.");

        ComparisonPage comparisonPage = catalogPage.clickCompareNow();
        sleep(1500);
        Assert.assertTrue(comparisonPage.isOnComparisonPage(),
                "Phai o trang so sanh. URL: " + comparisonPage.getCurrentUrl());
        Assert.assertEquals(comparisonPage.getActualProductCount(), 2,
                "Bang so sanh phai co 2 SP.");

        // Step 4: Bam nut "MUA NGAY" cua SP1
        Assert.assertTrue(comparisonPage.hasBuyNowButton(0),
                "SP dau tien phai co nut 'MUA NGAY'.");
        CartPage cartAfter = comparisonPage.clickBuyNowButton(0);

        // Step 5: Kiem tra SP1 co trong gio hang va so luong tang dung 1
        Assert.assertTrue(cartAfter.hasItemByName(sp1Name),
                "Phai tim thay SP1 '" + sp1Name + "' trong gio hang sau khi mua.");
        int qtyAfter1 = cartAfter.getItemQuantityByName(sp1Name);
        Assert.assertEquals(qtyAfter1, qtyBefore1 + 1,
                "So luong SP1 moi phai bang qtyBefore + 1. Before=" + qtyBefore1 + " After=" + qtyAfter1);

        // Step 6: Kiem tra SP1 duoc mac dinh checked
        Assert.assertTrue(cartAfter.isItemCheckedByName(sp1Name),
                "SP1 '" + sp1Name + "' phai duoc mac dinh checked sau khi mua.");
    }

}
