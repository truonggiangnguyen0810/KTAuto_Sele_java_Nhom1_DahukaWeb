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


