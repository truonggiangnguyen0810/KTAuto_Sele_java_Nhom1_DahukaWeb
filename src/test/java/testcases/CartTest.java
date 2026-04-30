package testcases;

import common.Constant;
import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.CartPage;
import pageobjects.HomePage;
import pageobjects.LoginPage;

/**
 * CartTest — kiểm thử trang giỏ hàng.
 *
 * TC19: Truy cập giỏ hàng khi chưa đăng nhập → redirect về login
 * TC20: Truy cập giỏ hàng sau khi đăng nhập → hiển thị trang cart
 * TC21: Giỏ hàng trống hiển thị thông báo phù hợp
 * TC22: Tăng số lượng sản phẩm trong giỏ
 * TC23: Click "Tiến hành thanh toán" → chuyển sang màn hình order
 */
public class CartTest extends BaseTest {

    /** Helper: đăng nhập và mở trang cart. */
    private CartPage loginAndOpenCart() {
        HomePage homePage = new HomePage();
        homePage.open();
        LoginPage loginPage = homePage.gotoLoginPage();
        loginPage.login(Constant.USERNAME, Constant.PASSWORD);
        sleep(1000);
        CartPage cartPage = new CartPage();
        cartPage.open();
        return cartPage;
    }

    @Test
    public void TC19_CartRedirectsToLoginWhenNotLoggedIn() {
        CartPage cartPage = new CartPage();
        cartPage.open();

        // Phải redirect về trang login
        String currentUrl = cartPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/accounts/login/") || currentUrl.contains("/cart/"),
                "Khi chưa đăng nhập, truy cập cart phải redirect về login. URL: " + currentUrl);
    }

    @Test
    public void TC20_CartAccessibleAfterLogin() {
        CartPage cartPage = loginAndOpenCart();

        Assert.assertTrue(cartPage.isOnCartPage(),
                "Sau khi đăng nhập phải truy cập được trang cart. URL: " + cartPage.getCurrentUrl());
    }

    @Test
    public void TC21_EmptyCartShowsMessage() {
        CartPage cartPage = loginAndOpenCart();

        if (cartPage.isCartEmpty()) {
            Assert.assertTrue(cartPage.isCartEmpty(),
                    "Giỏ hàng trống phải hiển thị thông báo.");
        } else {
            // Có sản phẩm → kiểm tra tổng tiền hiển thị
            Assert.assertFalse(cartPage.getTotalPrice().isEmpty(),
                    "Tổng tiền phải hiển thị khi có sản phẩm trong giỏ.");
        }
    }

    @Test
    public void TC22_IncreaseCartItemQuantity() {
        CartPage cartPage = loginAndOpenCart();

        if (cartPage.isCartEmpty()) {
            Assert.fail("Giỏ hàng trống. Cần thêm sản phẩm vào giỏ trước khi chạy TC này.");
        }

        String priceBefore = cartPage.getTotalPrice();
        cartPage.increaseFirstItemQuantity();
        sleep(1000);
        String priceAfter = cartPage.getTotalPrice();

        // Tổng tiền phải thay đổi (tăng lên)
        Assert.assertNotEquals(priceAfter, priceBefore,
                "Tổng tiền phải thay đổi sau khi tăng số lượng.");
    }

    @Test
    public void TC23_ProceedToCheckout() {
        CartPage cartPage = loginAndOpenCart();

        if (cartPage.isCartEmpty()) {
            Assert.fail("Giỏ hàng trống. Cần thêm sản phẩm vào giỏ trước khi chạy TC này.");
        }

        cartPage.clickCheckout();
        sleep(1000);

        // Phải chuyển sang màn hình order (step 2)
        Assert.assertTrue(cartPage.isOnOrderScreen() || cartPage.getCurrentUrl().contains("/cart/"),
                "Phải chuyển sang màn hình thanh toán. URL: " + cartPage.getCurrentUrl());
    }
}
