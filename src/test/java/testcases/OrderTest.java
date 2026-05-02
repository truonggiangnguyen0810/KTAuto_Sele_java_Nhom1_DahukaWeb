package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.HomePage;
import pageobjects.LoginPage;
import pageobjects.OrderPage;

/**
 * OrderTest — theo TỔNG HỢP TEST CASE.xlsx (Sheet: TestAuto)
 *
 * URL thực tế: /account/purchases/ (không phải /account/orders/)
 *
 * ORD-001: Xem danh sách đơn hàng khi có đơn
 * ORD-002: Xem danh sách khi chưa có đơn nào
 * ORD-003: Truy cập trang đơn hàng khi chưa đăng nhập
 * ORD-004: Phân trang khi có nhiều hơn 5 đơn hàng
 * ORD-005: Nút 'Hủy đơn' chỉ hiển thị với đơn pending/processing
 * ORD-006: Nút 'Mua lại' hiển thị trên tất cả đơn hàng
 * ORD-007: Đơn hàng sắp xếp theo thời gian mới nhất
 * ORD-008: Xem chi tiết đơn hàng hợp lệ
 * ORD-009: Thanh trạng thái hiển thị đúng theo trạng thái
 * ORD-010: Nút 'Hủy đơn hàng' ẩn khi đơn đã hoàn thành
 * ORD-011: Truy cập chi tiết đơn của người khác → 404
 * ORD-012: Truy cập chi tiết đơn với ID không tồn tại → 404
 * ORD-014: Hủy đơn thành công với lý do có sẵn
 * ORD-021: Click 'Mua lại' trên đơn hàng đã hoàn thành
 */
public class OrderTest extends BaseTest {

    /** Helper: đăng nhập tài khoản chính và mở trang đơn hàng. */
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

    /** Helper: đăng nhập tài khoản phụ và mở trang đơn hàng. */
    private OrderPage loginAccount2AndOpenOrders() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME2, Constant.PASSWORD2);
        sleep(1000);
        OrderPage orderPage = new OrderPage();
        orderPage.open();
        return orderPage;
    }

    // ----------------------------------------------------------------
    // ORD-001: Xem danh sách đơn hàng khi có đơn
    // ----------------------------------------------------------------
    @Test
    public void ORD001_ViewOrderListWithOrders() {
        OrderPage orderPage = loginAndOpenOrders();

        Assert.assertTrue(orderPage.isOnOrderListPage(),
                "Phải ở trang danh sách đơn hàng. URL: " + orderPage.getCurrentUrl());
        Assert.assertTrue(orderPage.getOrderCount() > 0,
                "Phải hiển thị danh sách đơn hàng khi tài khoản có đơn.");
        Assert.assertFalse(orderPage.getFirstOrderCode().isEmpty(),
                "Mã đơn hàng phải hiển thị.");
        Assert.assertTrue(orderPage.hasReorderButton(),
                "Phải có nút 'Mua lại' trên đơn hàng.");
        Assert.assertTrue(orderPage.hasViewDetailButton(),
                "Phải có nút 'Xem chi tiết' trên đơn hàng.");
    }

    // ----------------------------------------------------------------
    // ORD-002: Xem danh sách khi chưa có đơn nào
    // ----------------------------------------------------------------
    @Test
    public void ORD002_ViewOrderListWhenEmpty() {
        OrderPage orderPage = loginAccount2AndOpenOrders();

        Assert.assertTrue(orderPage.isOnOrderListPage(),
                "Phải ở trang danh sách đơn hàng. URL: " + orderPage.getCurrentUrl());
        Assert.assertTrue(orderPage.isOrderListEmpty(),
                "Phải hiển thị thông báo 'Bạn chưa có đơn hàng nào' khi không có đơn.");
    }

    // ----------------------------------------------------------------
    // ORD-003: Truy cập trang đơn hàng khi chưa đăng nhập
    // ----------------------------------------------------------------
    @Test
    public void ORD003_AccessOrdersWithoutLogin() {
        OrderPage orderPage = new OrderPage();
        orderPage.open();

        String currentUrl = orderPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/accounts/login/") || !currentUrl.contains("/account/purchases/"),
                "Khi chưa đăng nhập, không được truy cập trang đơn hàng. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // ORD-004: Phân trang khi có nhiều hơn 5 đơn hàng
    // ----------------------------------------------------------------
    @Test
    public void ORD004_PaginationWithMoreThan5Orders() {
        OrderPage orderPage = loginAndOpenOrders();

        Assert.assertTrue(orderPage.isOnOrderListPage(), "Phải ở trang danh sách đơn hàng.");

        if (orderPage.hasPagination()) {
            Assert.assertTrue(orderPage.getOrderCount() <= 5,
                    "Mỗi trang phải hiển thị tối đa 5 đơn hàng. Actual: " + orderPage.getOrderCount());
            orderPage.goToNextPage();
            sleep(1000);
            Assert.assertTrue(orderPage.getOrderCount() > 0, "Trang 2 phải có đơn hàng.");
        } else {
            Assert.assertTrue(orderPage.getOrderCount() <= 5,
                    "Không có phân trang → số đơn phải ≤ 5. Actual: " + orderPage.getOrderCount());
        }
    }

    // ----------------------------------------------------------------
    // ORD-005: Nút 'Hủy đơn' chỉ hiển thị với đơn pending/processing
    // Lưu ý: Nút hủy nằm trong trang chi tiết (modal), không phải danh sách.
    // TC này kiểm tra đơn completed KHÔNG có nút hủy trong trang chi tiết.
    // ----------------------------------------------------------------
    @Test
    public void ORD005_CancelButtonVisibility() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() == 0) {
            Assert.fail("Không có đơn hàng để kiểm tra.");
        }

        // Kiểm tra đơn completed không có nút hủy trong trang chi tiết
        if (orderPage.hasCompletedOrder()) {
            orderPage.viewFirstCompletedOrder();
            sleep(1000);
            Assert.assertFalse(orderPage.hasCancelButtonOnDetail(),
                    "Đơn đã hoàn thành không được có nút 'Hủy đơn hàng'.");
        } else {
            // Không có đơn completed → kiểm tra đơn pending/processing có nút hủy
            if (orderPage.hasCancellableOrder()) {
                orderPage.viewOrderDetail(0);
                sleep(1000);
                Assert.assertTrue(orderPage.hasCancelButtonOnDetail(),
                        "Đơn pending/processing phải có nút 'Hủy đơn hàng'.");
            }
        }
    }

    // ----------------------------------------------------------------
    // ORD-006: Nút 'Mua lại' hiển thị trên tất cả đơn hàng
    // ----------------------------------------------------------------
    @Test
    public void ORD006_ReorderButtonOnAllOrders() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() == 0) {
            Assert.fail("Không có đơn hàng để kiểm tra.");
        }

        Assert.assertTrue(orderPage.allOrdersHaveReorderButton(),
                "Tất cả đơn hàng phải có nút 'Mua lại' bất kể trạng thái.");
    }

    // ----------------------------------------------------------------
    // ORD-007: Đơn hàng sắp xếp theo thời gian mới nhất
    // ----------------------------------------------------------------
    @Test
    public void ORD007_OrdersSortedByNewest() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() < 2) {
            Assert.fail("Cần ít nhất 2 đơn hàng để kiểm tra thứ tự sắp xếp.");
        }

        Assert.assertTrue(orderPage.isOrdersSortedByNewest(),
                "Đơn hàng phải được sắp xếp theo thời gian mới nhất (ngày đặt giảm dần).");
    }

    // ----------------------------------------------------------------
    // ORD-008: Xem chi tiết đơn hàng hợp lệ
    // ----------------------------------------------------------------
    @Test
    public void ORD008_ViewOrderDetail() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() == 0) {
            Assert.fail("Không có đơn hàng. Cần đặt hàng trước khi chạy TC này.");
        }

        orderPage.viewOrderDetail(0);
        sleep(1000);

        Assert.assertTrue(orderPage.isOnOrderDetailPage(),
                "Phải chuyển sang trang chi tiết đơn hàng. URL: " + orderPage.getCurrentUrl());
        Assert.assertFalse(orderPage.getDetailOrderCode().isEmpty(), "Mã đơn hàng phải hiển thị.");
        Assert.assertTrue(orderPage.hasReceiverInfo(),              "Thông tin nhận hàng phải hiển thị.");
        Assert.assertTrue(orderPage.hasProductList(),               "Danh sách sản phẩm phải hiển thị.");
        Assert.assertTrue(orderPage.hasStatusSteps(),               "Tình trạng đơn hàng (4 bước) phải hiển thị.");
        Assert.assertTrue(orderPage.hasPaymentInfo(),               "Thông tin thanh toán phải hiển thị.");
        Assert.assertTrue(orderPage.hasTotalAmount(),               "Tổng tiền phải hiển thị.");
    }

    // ----------------------------------------------------------------
    // ORD-009: Thanh trạng thái hiển thị đúng theo trạng thái
    // ----------------------------------------------------------------
    @Test
    public void ORD009_StatusStepsDisplayCorrectly() {
        OrderPage orderPage = loginAndOpenOrders();

        if (orderPage.getOrderCount() == 0) {
            Assert.fail("Không có đơn hàng để kiểm tra.");
        }

        orderPage.viewOrderDetail(0);
        sleep(1000);

        // Bước 1 (Chờ xử lý) luôn active
        Assert.assertTrue(orderPage.isFirstStatusStepActive(),
                "Bước 1 'Chờ xử lý' phải luôn active.");
        Assert.assertTrue(orderPage.getActiveStatusStepCount() >= 1,
                "Phải có ít nhất 1 bước active trong thanh trạng thái.");
    }

    // ----------------------------------------------------------------
    // ORD-010: Nút 'Hủy đơn hàng' ẩn khi đơn đã hoàn thành
    // ----------------------------------------------------------------
    @Test
    public void ORD010_CancelButtonHiddenForCompletedOrder() {
        OrderPage orderPage = loginAndOpenOrders();

        if (!orderPage.hasCompletedOrder()) {
            Assert.fail("Không có đơn hàng đã hoàn thành để kiểm tra.");
        }

        orderPage.viewFirstCompletedOrder();
        sleep(1000);

        Assert.assertFalse(orderPage.hasCancelButtonOnDetail(),
                "Đơn đã hoàn thành không được hiển thị nút 'Hủy đơn hàng'.");
    }

    // ----------------------------------------------------------------
    // ORD-011: Truy cập chi tiết đơn của người khác → 404
    // ----------------------------------------------------------------
    @Test
    public void ORD011_AccessOtherUserOrderReturns404() {
        // Lấy ID đơn hàng của tài khoản phụ
        OrderPage orderPageAcc2 = loginAccount2AndOpenOrders();
        String otherOrderId = orderPageAcc2.getFirstOrderId();

        if (otherOrderId == null || otherOrderId.isEmpty()) {
            Assert.fail("Tài khoản phụ chưa có đơn hàng. Cần tạo đơn cho tài khoản phụ.");
        }

        // Đăng nhập tài khoản chính, truy cập đơn của tài khoản phụ
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);

        OrderPage orderPage = new OrderPage();
        orderPage.openOrderDetail(otherOrderId);
        sleep(1000);

        Assert.assertTrue(orderPage.is404Page(),
                "Truy cập đơn hàng của người khác phải trả về 404. URL: " + orderPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // ORD-012: Truy cập chi tiết đơn với ID không tồn tại → 404
    // ----------------------------------------------------------------
    @Test
    public void ORD012_AccessNonExistentOrderReturns404() {
        OrderPage orderPage = loginAndOpenOrders();
        orderPage.openOrderDetail("99999");
        sleep(1000);

        Assert.assertTrue(orderPage.is404Page(),
                "Truy cập đơn hàng ID không tồn tại phải trả về 404. URL: " + orderPage.getCurrentUrl());
    }

    // ----------------------------------------------------------------
    // ORD-014: Hủy đơn thành công với lý do có sẵn
    // Lưu ý: Cancel dùng modal với textarea, không phải radio buttons.
    // ----------------------------------------------------------------
    @Test
    public void ORD014_CancelOrderWithPresetReason() {
        OrderPage orderPage = loginAndOpenOrders();

        if (!orderPage.hasCancellableOrder()) {
            Assert.fail("Không có đơn hàng pending/processing để hủy.");
        }

        // Vào trang chi tiết đơn hàng có thể hủy
        orderPage.cancelFirstCancellableOrder();
        sleep(1000);

        Assert.assertTrue(orderPage.isOnOrderDetailPage(),
                "Phải chuyển sang trang chi tiết đơn hàng. URL: " + orderPage.getCurrentUrl());

        // Click nút Hủy đơn hàng → mở modal
        orderPage.clickCancelFromDetail();
        sleep(500);

        // Nhập lý do vào textarea
        orderPage.enterCancelReason("Đặt nhầm/đặt trùng");
        orderPage.confirmCancel();
        sleep(2000);

        // Sau khi hủy → redirect về trang chi tiết hoặc danh sách
        String currentUrl = orderPage.getCurrentUrl();
        Assert.assertTrue(
                currentUrl.contains("/account/purchases/"),
                "Sau khi hủy phải redirect về trang đơn hàng. URL: " + currentUrl);
    }

    // ----------------------------------------------------------------
    // ORD-021: Click 'Mua lại' trên đơn hàng đã hoàn thành
    // ----------------------------------------------------------------
    @Test
    public void ORD021_ReorderCompletedOrder() {
        OrderPage orderPage = loginAndOpenOrders();

        if (!orderPage.hasCompletedOrder()) {
            Assert.fail("Không có đơn hàng đã hoàn thành để test Mua lại.");
        }

        orderPage.clickReorderOnFirstCompletedOrder();
        sleep(1500);

        // Sau khi click Mua lại → redirect về trang giỏ hàng (/cart/)
        String currentUrl = orderPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/cart/"),
                "Sau khi click 'Mua lại' phải redirect về trang giỏ hàng. URL: " + currentUrl);
    }
}
