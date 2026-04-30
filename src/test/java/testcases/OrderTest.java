package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.HomePage;
import pageobjects.LoginPage;
import pageobjects.OrderPage;

/**
 * OrderTest — kiểm thử trang quản lý đơn hàng.
 *
 * TC34: Xem danh sách đơn hàng sau khi đăng nhập
 * TC35: Xem chi tiết đơn hàng đầu tiên
 * TC36: Mở trang hủy đơn hàng
 * TC37: Hủy đơn hàng với lý do hợp lệ
 */
public class OrderTest extends BaseTest {

    /** Helper: đăng nhập và mở trang đơn hàng. */
    private OrderPage loginAndOpenOrders() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);
        OrderPage orderPage = new OrderPage();
        orderPage.open();
        return orderPage;
    }

    @Test
    public void TC34_OrderListLoadsAfterLogin() {
        OrderPage orderPage = loginAndOpenOrders();

        Assert.assertTrue(orderPage.isOnOrderListPage(),
                "Phải ở trang danh sách đơn hàng. URL: " + orderPage.getCurrentUrl());
    }

    @Test
    public void TC35_ViewOrderDetail() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() == 0) {
            Assert.fail("Không có đơn hàng nào. Cần đặt hàng trước khi chạy TC này.");
        }

        orderPage.viewOrderDetail(0);
        sleep(1000);

        Assert.assertTrue(orderPage.isOnOrderDetailPage(),
                "Phải chuyển sang trang chi tiết đơn hàng. URL: " + orderPage.getCurrentUrl());
        Assert.assertFalse(orderPage.getDetailOrderCode().isEmpty(),
                "Mã đơn hàng phải hiển thị trên trang chi tiết.");
    }

    @Test
    public void TC36_OpenCancelOrderPage() {
        OrderPage orderPage = loginAndOpenOrders();

        if (!orderPage.hasCancellableOrder()) {
            Assert.fail("Không có đơn hàng nào có thể hủy (trạng thái pending/processing).");
        }

        orderPage.cancelFirstCancellableOrder();
        sleep(500);

        Assert.assertTrue(orderPage.isOnCancelPage(),
                "Phải chuyển sang trang hủy đơn hàng. URL: " + orderPage.getCurrentUrl());
    }

    @Test
    public void TC37_CancelOrderWithReason() {
        OrderPage orderPage = loginAndOpenOrders();

        if (!orderPage.hasCancellableOrder()) {
            Assert.fail("Không có đơn hàng nào có thể hủy.");
        }

        orderPage.cancelFirstCancellableOrder();
        sleep(500);

        // Chọn lý do hủy đầu tiên
        orderPage.selectCancelReason(0);
        orderPage.confirmCancel();
        sleep(1000);

        // Sau khi hủy → redirect về trang đơn hàng hoặc chi tiết
        String currentUrl = orderPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/orders/"),
                "Sau khi hủy phải redirect về trang đơn hàng. URL: " + currentUrl);
    }
}
