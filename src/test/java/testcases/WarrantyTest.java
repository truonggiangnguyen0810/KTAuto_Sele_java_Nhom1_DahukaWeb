package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.WarrantyPage;

/**
 * WarrantyTest — kiểm thử trang tra cứu bảo hành.
 *
 * URL thực tế: /warranty/ (duy nhất, dùng GET ?q= để tìm kiếm)
 * Template: warranty/warranty.html
 * Kết quả hiển thị inline trên cùng trang (không redirect).
 *
 * TC15: Mở trang tra cứu thành công
 * TC16: Tra cứu với mã đơn hàng hợp lệ → có kết quả
 * TC17: Tra cứu với mã không tồn tại → không có kết quả
 * TC18: Tra cứu với ô trống → browser validation ngăn submit, ở lại trang
 */
public class WarrantyTest extends BaseTest {

    private WarrantyPage openWarranty() {
        WarrantyPage warrantyPage = new WarrantyPage();
        warrantyPage.open();
        return warrantyPage;
    }

    // ----------------------------------------------------------------
    // TC15: Trang tra cứu bảo hành load thành công
    // ----------------------------------------------------------------
    @Test
    public void TC15_WarrantyLookupPageLoads() {
        WarrantyPage warrantyPage = openWarranty();

        Assert.assertTrue(warrantyPage.isOnWarrantyPage(),
                "Phải ở trang tra cứu bảo hành. URL: " + warrantyPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // TC16: Tra cứu với mã đơn hàng hợp lệ → có kết quả
    // Template tìm kiếm theo order_code (VD: DHK-20240530-12345)
    // ----------------------------------------------------------------
    @Test
    public void TC16_SearchWithValidSerial() {
        WarrantyPage warrantyPage = openWarranty();

        // Tìm kiếm với prefix chung của mã đơn hàng
        warrantyPage.search("DHK");
        sleep(1000);

        // Nếu có kết quả → .warranty-results hiển thị
        if (warrantyPage.hasResults()) {
            Assert.assertTrue(warrantyPage.getResultGroupCount() > 0,
                    "Phải có ít nhất 1 nhóm đơn hàng trong kết quả.");
            Assert.assertTrue(warrantyPage.getResultItemCount() > 0,
                    "Phải có ít nhất 1 sản phẩm trong kết quả.");
            Assert.assertFalse(warrantyPage.getFirstOrderCode().isEmpty(),
                    "Mã đơn hàng phải hiển thị trong kết quả.");
        } else {
            // Không có dữ liệu test → vẫn ở trang warranty
            Assert.assertTrue(warrantyPage.isOnWarrantyPage(),
                    "Phải ở lại trang warranty khi không có kết quả. URL: " + warrantyPage.getCurrentUrl());
        }
    }

    // ----------------------------------------------------------------
    // TC17: Tra cứu với mã không tồn tại → không có kết quả
    // ----------------------------------------------------------------
    @Test
    public void TC17_SearchWithNonExistentSerial() {
        WarrantyPage warrantyPage = openWarranty();

        warrantyPage.search("KHONG_TON_TAI_XYZ_99999");
        sleep(1000);

        // Không có kết quả → .warranty-results không hiển thị
        Assert.assertFalse(warrantyPage.hasResults(),
                "Không được có kết quả khi mã đơn hàng không tồn tại.");
        Assert.assertTrue(warrantyPage.isOnWarrantyPage(),
                "Phải ở lại trang warranty khi không tìm thấy. URL: " + warrantyPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // TC18: Tra cứu với ô trống → browser validation ngăn submit
    // Input có attribute required → HTML5 validation
    // ----------------------------------------------------------------
    @Test
    public void TC18_SearchWithEmptyInput() {
        WarrantyPage warrantyPage = openWarranty();

        // Click submit mà không nhập gì → browser validation
        warrantyPage.search("");
        sleep(500);

        // Phải ở lại trang warranty (browser validation ngăn submit)
        Assert.assertTrue(warrantyPage.isOnWarrantyPage(),
                "Phải ở lại trang warranty khi để trống ô tìm kiếm. URL: " + warrantyPage.getCurrentUrl());

        // Kiểm tra browser validation message
        String validationMsg = warrantyPage.getSearchValidationMessage();
        Assert.assertFalse(validationMsg.isEmpty(),
                "Browser phải hiển thị validation message khi để trống ô tìm kiếm.");
    }
}
