package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.CartPage;
import pageobjects.CheckoutPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;
import pageobjects.OrderPage;
import pageobjects.ProductDetailPage;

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
        orderPage.waitForOrdersToLoad();
        return orderPage;
    }

    /** Helper: tạo một đơn hàng mẫu nếu tài khoản chưa có đơn nào. */
    private OrderPage ensureOrderExists() {
        OrderPage orderPage = loginAndOpenOrders();
        if (orderPage.getOrderCount() > 0) {
            return orderPage;
        }

        CartPage cartPage = new CartPage();
        cartPage.open();
        cartPage.waitForCartToLoad();
        cartPage.clearCart();
        cartPage.waitForCartToLoad();

        ProductDetailPage detailPage = new ProductDetailPage();

        detailPage.openById(Constant.SAMPLE_PRODUCT_ID);
        detailPage.clickAddToCart();
        sleep(1000);

        cartPage.open();
        cartPage.waitForCartToLoad();

        CheckoutPage checkoutPage = cartPage.clickCheckout();
        checkoutPage.waitForCheckout();
        checkoutPage.selectTransfer();
        checkoutPage.confirmPayment();
        checkoutPage.waitForSuccess();

        sleep(1000);
        orderPage.open();
        orderPage.waitForOrdersToLoad();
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
        OrderPage orderPage = ensureOrderExists();

        Assert.assertTrue(orderPage.getOrderCount() > 0,
                "Cần có đơn hàng để xem chi tiết.");

        String orderCodeBefore = orderPage.getFirstOrderCode();
        Assert.assertFalse(orderCodeBefore.isEmpty(),
                "Mã đơn hàng phải hiển thị ở danh sách.");

        orderPage.viewOrderDetail(0);
        sleep(1000);

        Assert.assertTrue(orderPage.isOnOrderDetailPage(),
                "Phải chuyển sang trang chi tiết đơn hàng. URL: " + orderPage.getCurrentUrl());
        Assert.assertFalse(orderPage.getDetailOrderCode().isEmpty(),
                "Mã đơn hàng phải hiển thị trên trang chi tiết.");
        Assert.assertEquals(orderPage.getDetailOrderCode(), orderCodeBefore,
                "Mã đơn hàng ở danh sách và chi tiết phải khớp nhau.");
        Assert.assertFalse(orderPage.getActiveOrderStatusText().isEmpty(),
                "Trạng thái đơn hàng active phải hiển thị trên trang chi tiết.");
        Assert.assertFalse(orderPage.getFirstOrderTotal().isEmpty(),
                "Tổng tiền đơn hàng phải hiển thị ở danh sách hoặc chi tiết.");
    }

    @Test
    public void TC36_OpenCancelOrderPage() {
        OrderPage orderPage = ensureOrderExists();

        if (!orderPage.hasCancellableOrder()) {
            Assert.fail("Không có đơn hàng nào có thể hủy (trạng thái pending/processing).");
        }

        orderPage.viewOrderDetail(0);
        sleep(500);
        orderPage.clickCancelFromDetail();
        sleep(500);

        Assert.assertTrue(orderPage.isOnCancelPage(),
                "Phải chuyển sang trang hủy đơn hàng. URL: " + orderPage.getCurrentUrl());
    }

    @Test
    public void TC37_CancelOrderWithReason() {
        OrderPage orderPage = ensureOrderExists();

        if (!orderPage.hasCancellableOrder()) {
            Assert.fail("Không có đơn hàng nào có thể hủy.");
        }

        int countBefore = orderPage.getOrderCount();
        String statusBefore = orderPage.getFirstOrderStatus();
        Assert.assertFalse(statusBefore.isEmpty(),
                "Trạng thái đơn hàng phải hiển thị trước khi hủy.");

        orderPage.viewOrderDetail(0);
        sleep(500);
        orderPage.clickCancelFromDetail();
        sleep(500);

        // Chọn lý do hủy đầu tiên
        orderPage.selectCancelReason(0);
        orderPage.confirmCancel();
        sleep(1000);

        String currentUrl = orderPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/orders/"),
                "Sau khi hủy phải redirect về trang đơn hàng. URL: " + currentUrl);
        Assert.assertTrue(orderPage.getOrderCount() <= countBefore,
                "Sau khi hủy đơn, số đơn hiển thị không được tăng lên.");
    }
}
