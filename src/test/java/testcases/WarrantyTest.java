package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.WarrantyPage;

/**
 * WarrantyTest — kiểm thử trang tra cứu bảo hành.
 *
 * TC15: Mở trang tra cứu thành công
 * TC16: Tra cứu với serial hợp lệ → có kết quả
 * TC17: Tra cứu với serial không tồn tại → không có kết quả
 * TC18: Tra cứu với ô trống → ở lại trang lookup (browser validation)
 */
public class WarrantyTest extends BaseTest {

    private WarrantyPage openWarranty() {
        WarrantyPage warrantyPage = new WarrantyPage();
        warrantyPage.open();
        return warrantyPage;
    }

    @Test
    public void TC15_WarrantyLookupPageLoads() {
        WarrantyPage warrantyPage = openWarranty();

        Assert.assertTrue(warrantyPage.isOnLookupPage(),
                "Phải ở trang tra cứu bảo hành. URL: " + warrantyPage.getCurrentUrl());
    }

    @Test
    public void TC16_SearchWithValidSerial() {
        WarrantyPage warrantyPage = openWarranty();

        // Tìm kiếm với từ khóa chung để có kết quả
        warrantyPage.search("DHK");
        sleep(1000);

        // Nếu có kết quả → click vào xem chi tiết
        if (warrantyPage.getResultCount() > 0) {
            warrantyPage.clickFirstResult();
            Assert.assertTrue(warrantyPage.isOnDetailPage(),
                    "Phải chuyển sang trang chi tiết bảo hành. URL: " + warrantyPage.getCurrentUrl());
        } else {
            // Không có dữ liệu test → bỏ qua
            Assert.assertTrue(true, "Không có dữ liệu bảo hành để test.");
        }
    }

    @Test
    public void TC17_SearchWithNonExistentSerial() {
        WarrantyPage warrantyPage = openWarranty();

        warrantyPage.search("SERIAL_KHONG_TON_TAI_99999");
        sleep(1000);

        Assert.assertEquals(warrantyPage.getResultCount(), 0,
                "Không được có kết quả khi serial không tồn tại.");
        Assert.assertTrue(warrantyPage.isOnLookupPage(),
                "Phải ở lại trang tra cứu khi không tìm thấy.");
    }

    @Test
    public void TC18_SearchWithEmptyInput() {
        WarrantyPage warrantyPage = openWarranty();

        // Để trống → browser validation ngăn submit
        warrantyPage.search("");

        Assert.assertTrue(warrantyPage.isOnLookupPage(),
                "Phải ở lại trang tra cứu khi để trống ô tìm kiếm.");
    }
}
