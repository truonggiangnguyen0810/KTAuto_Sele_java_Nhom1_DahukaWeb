# DAHUKA AutoTest

Dự án kiểm thử tự động cho website **DAHUKA** — bán máy lọc nước Mutosi.

---

## Công nghệ sử dụng

| Công nghệ | Phiên bản |
|---|---|
| Java | 21 |
| Selenium WebDriver | 4.20.0 |
| TestNG | 7.10.0 |
| ExtentReports | 5.1.1 |
| Maven | 3.x |
| ChromeDriver | tự động qua WebDriverManager |

---

## Cấu trúc dự án

```
dahukatest/
├── src/main/java/
│   ├── common/
│   │   ├── Constant.java           # URL, tài khoản test, dữ liệu dùng chung
│   │   ├── DriverManager.java      # Quản lý WebDriver (ThreadLocal)
│   │   └── Utilities.java          # Hàm tiện ích (random phone, random string...)
│   └── pageobjects/
│       ├── GeneralPage.java        # Base page — header/nav/logout/toast
│       ├── HomePage.java           # Trang chủ + bypass ngrok warning
│       ├── LoginPage.java          # /accounts/login/
│       ├── RegisterPage.java       # /accounts/signup/
│       ├── CatalogPage.java        # /catalog/
│       ├── ProductDetailPage.java  # /product/<id>/
│       ├── ComparisonPage.java     # /comparison/
│       ├── WarrantyPage.java       # /warranty/lookup/ và /warranty/detail/<serial>/
│       ├── CartPage.java           # /cart/
│       ├── ProfilePage.java        # /account/profile/
│       ├── ChangePasswordPage.java # /account/change-password/
│       ├── AddressPage.java        # /account/addresses/ (list + add + edit + delete)
│       └── OrderPage.java          # /account/orders/ (list + detail + cancel)
├── src/test/java/testcases/
│   ├── BaseTest.java               # Setup/teardown + ExtentReports
│   ├── LoginTest.java              # TC01–TC05
│   ├── RegisterTest.java           # TC06–TC10
│   ├── CatalogTest.java            # TC11–TC14
│   ├── WarrantyTest.java           # TC15–TC18
│   ├── CartTest.java               # TC19–TC23
│   ├── ProfileTest.java            # TC24–TC28
│   ├── AddressTest.java            # TC29–TC33
│   └── OrderTest.java              # TC34–TC37
├── evidence/
│   ├── html-reports/               # Báo cáo HTML (tự động tạo)
│   └── screenshots/                # Ảnh chụp màn hình (tự động tạo)
├── testng.xml                      # Cấu hình 37 test cases
└── pom.xml
```

---

## Danh sách Test Cases

### Khách vãng lai (không cần đăng nhập)

| TC | Module | Mô tả |
|---|---|---|
| TC01 | Login | Đăng nhập thành công với tài khoản hợp lệ |
| TC02 | Login | Để trống số điện thoại |
| TC03 | Login | Để trống mật khẩu |
| TC04 | Login | Nhập sai mật khẩu |
| TC05 | Login | Tài khoản không tồn tại |
| TC06 | Register | Đăng ký thành công với thông tin hợp lệ |
| TC07 | Register | SĐT đã tồn tại trong hệ thống |
| TC08 | Register | Mật khẩu và xác nhận không khớp |
| TC09 | Register | Để trống các trường bắt buộc |
| TC10 | Register | SĐT không hợp lệ (quá ngắn) |
| TC11 | Catalog | Trang danh sách sản phẩm load thành công |
| TC12 | Catalog | Click "Tìm hiểu thêm" → chuyển sang trang chi tiết |
| TC13 | Catalog | Thêm 2 sản phẩm vào so sánh → thanh compare bar hiển thị |
| TC14 | Catalog | URL trang catalog đúng định dạng |
| TC15 | Warranty | Trang tra cứu bảo hành load thành công |
| TC16 | Warranty | Tra cứu với serial hợp lệ → có kết quả |
| TC17 | Warranty | Tra cứu với serial không tồn tại → không có kết quả |
| TC18 | Warranty | Tra cứu với ô trống → ở lại trang lookup |

### Khách hàng đã đăng nhập

| TC | Module | Mô tả |
|---|---|---|
| TC19 | Cart | Truy cập giỏ hàng khi chưa đăng nhập → redirect về login |
| TC20 | Cart | Truy cập giỏ hàng sau khi đăng nhập |
| TC21 | Cart | Giỏ hàng trống hiển thị thông báo phù hợp |
| TC22 | Cart | Tăng số lượng sản phẩm → tổng tiền thay đổi |
| TC23 | Cart | Click "Tiến hành thanh toán" → chuyển sang màn hình order |
| TC24 | Profile | Trang profile load thành công sau khi đăng nhập |
| TC25 | Profile | Cập nhật họ tên thành công |
| TC26 | Profile | Điều hướng sang trang đổi mật khẩu |
| TC27 | ChangePassword | Đổi mật khẩu với mật khẩu cũ sai → hiển thị lỗi |
| TC28 | ChangePassword | Đổi mật khẩu với confirm không khớp → hiển thị lỗi |
| TC29 | Address | Trang danh sách địa chỉ load thành công |
| TC30 | Address | Mở form thêm địa chỉ mới |
| TC31 | Address | Thêm địa chỉ với trường bắt buộc để trống → hiển thị lỗi |
| TC32 | Address | Mở form sửa địa chỉ đầu tiên |
| TC33 | Address | Xóa địa chỉ đầu tiên → số lượng giảm đi 1 |
| TC34 | Order | Trang danh sách đơn hàng load thành công |
| TC35 | Order | Xem chi tiết đơn hàng đầu tiên |
| TC36 | Order | Mở trang hủy đơn hàng |
| TC37 | Order | Hủy đơn hàng với lý do hợp lệ |

---

## Cấu hình trước khi chạy

Mở `src/main/java/common/Constant.java` và kiểm tra các giá trị:

```java
public static final String SHOP_URL = "https://your-ngrok-url.ngrok-free.dev";
public static final String USERNAME  = "0xxxxxxxxx";   // Số điện thoại tài khoản test
public static final String PASSWORD  = "xxxxxxxxxx";   // Mật khẩu tài khoản test
```

> **Lưu ý:** Nếu dùng ngrok, URL thay đổi mỗi lần khởi động server. Cập nhật `SHOP_URL` trước mỗi lần chạy.

---

## Cách chạy

```bash
# Chạy toàn bộ suite (37 TC)
mvn clean test

# Chạy một test class
mvn clean test -Dtest=LoginTest

# Chạy một test case cụ thể
mvn clean test -Dtest=LoginTest#TC01_LoginSuccess

# Chạy nhiều class cùng lúc
mvn clean test -Dtest="LoginTest,RegisterTest,CatalogTest"
```

---

## Xem báo cáo

Sau khi chạy xong, báo cáo HTML được tạo tự động tại:

```
evidence/html-reports/TestReport_yyyyMMdd_HHmmss.html
```

Mở file đó bằng trình duyệt để xem kết quả từng TC kèm ảnh chụp màn hình.

---

## Hướng dẫn phát triển thêm Test Cases

### 1. Thêm test case vào module đã có

Ví dụ thêm TC mới vào `LoginTest.java`:

```java
@Test
public void TC06_LoginWithSpecialCharacters() {
    LoginPage loginPage = openLoginPage();
    loginPage.login("0123!@#$%", "password");

    String errorMsg = loginPage.getErrorMessage();
    Assert.assertFalse(errorMsg.isEmpty(),
            "Phải hiển thị lỗi khi SĐT chứa ký tự đặc biệt.");
}
```

Sau đó thêm vào `testng.xml`:

```xml
<test name="TC06_LoginWithSpecialCharacters" preserve-order="true">
    <classes><class name="testcases.LoginTest">
        <methods><include name="TC06_LoginWithSpecialCharacters"/></methods>
    </class></classes>
</test>
```

---

### 2. Thêm locator mới vào Page Object

Khi website thay đổi HTML hoặc cần tương tác với element mới, chỉnh sửa file Page Object tương ứng.

**Ví dụ** — thêm locator nút "Mua lại" vào `OrderPage.java`:

```java
// Thêm vào phần Locators
private final By btnReorder = By.cssSelector(".order-actions a:first-child");

// Thêm vào phần Actions
public void reorderFirst() {
    List<WebElement> orders = DriverManager.getDriver().findElements(rowOrders);
    if (!orders.isEmpty()) {
        orders.get(0).findElement(btnReorder).click();
    }
}
```

**Các loại locator thường dùng:**

| Loại | Ví dụ | Khi nào dùng |
|---|---|---|
| `By.id` | `By.id("id_username")` | Element có `id` duy nhất — ưu tiên dùng |
| `By.cssSelector` | `By.cssSelector(".btn-submit")` | Dùng class, attribute, cấu trúc DOM |
| `By.xpath` | `By.xpath("//button[text()='Lưu']")` | Khi cần tìm theo text hoặc quan hệ cha-con phức tạp |
| `By.name` | `By.name("username")` | Element có attribute `name` |
| `By.linkText` | `By.linkText("Đăng nhập")` | Link có text chính xác |

---

### 3. Tạo Page Object mới cho trang mới

**Bước 1** — Tạo file `src/main/java/pageobjects/TenTrangPage.java`:

```java
package pageobjects;

import common.Constant;
import common.DriverManager;
import org.openqa.selenium.By;

public class TenTrangPage extends GeneralPage {

    // 1. Khai báo locators
    private final By txtInput = By.id("id_input");
    private final By btnSubmit = By.cssSelector("button[type='submit']");
    private final By lblError = By.cssSelector(".error-message");

    // 2. Navigation — mở trang trực tiếp
    public void open() {
        DriverManager.getDriver().get(Constant.SHOP_URL + "/duong-dan-trang/");
    }

    // 3. Actions — thao tác với trang
    public void submitForm(String value) {
        DriverManager.getDriver().findElement(txtInput).sendKeys(value);
        DriverManager.getDriver().findElement(btnSubmit).click();
    }

    // 4. Getters — lấy thông tin từ trang
    public String getErrorMessage() {
        return DriverManager.getDriver().findElement(lblError).getText().trim();
    }

    // 5. Kiểm tra URL
    public boolean isOnPage() {
        return DriverManager.getDriver().getCurrentUrl().contains("/duong-dan-trang/");
    }

    public String getCurrentUrl() {
        return DriverManager.getDriver().getCurrentUrl();
    }
}
```

**Bước 2** — Tạo file `src/test/java/testcases/TenTrangTest.java`:

```java
package testcases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageobjects.HomePage;
import pageobjects.TenTrangPage;

public class TenTrangTest extends BaseTest {

    @Test
    public void TC_XX_TenTestCase() {
        // 1. Chuẩn bị — mở trang
        TenTrangPage page = new TenTrangPage();
        page.open();

        // 2. Thực hiện hành động
        page.submitForm("giá trị test");

        // 3. Kiểm tra kết quả
        Assert.assertTrue(page.isOnPage(), "Mô tả lỗi nếu fail.");
    }
}
```

**Bước 3** — Thêm vào `testng.xml`:

```xml
<test name="TC_XX_TenTestCase" preserve-order="true">
    <classes><class name="testcases.TenTrangTest">
        <methods><include name="TC_XX_TenTestCase"/></methods>
    </class></classes>
</test>
```

---

### 4. Xử lý chờ element (Explicit Wait)

Tránh dùng `sleep()` cứng. Dùng `WebDriverWait` để chờ element xuất hiện:

```java
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

// Chờ element hiển thị tối đa 5 giây
new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(By.id("id_element")));

// Chờ URL chứa chuỗi
new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(10))
        .until(ExpectedConditions.urlContains("/account/"));

// Chờ element có thể click
new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(5))
        .until(ExpectedConditions.elementToBeClickable(By.cssSelector(".btn-submit")));
```

---

### 5. Sử dụng dữ liệu động

Khi cần dữ liệu không trùng lặp giữa các lần chạy, dùng `Utilities`:

```java
import common.Utilities;

// Sinh SĐT ngẫu nhiên 10 số
String phone = Utilities.generateRandomPhone();  // VD: 0934521876

// Sinh chuỗi ngẫu nhiên
String suffix = Utilities.generateRandomString(6);  // VD: a3f9k2

// Sinh email ngẫu nhiên
String email = Utilities.generateRandomEmail();  // VD: testuser_a3f9k2@example.com
```

---

### 6. Cập nhật locator khi website thay đổi HTML

Khi chạy test bị lỗi `NoSuchElementException`, cần kiểm tra lại locator:

1. Mở trang web trong Chrome
2. Nhấn **F12** → tab **Elements**
3. Nhấn **Ctrl+F** trong DevTools, tìm kiếm element
4. Copy selector mới và cập nhật vào Page Object tương ứng

**Ví dụ** — nếu nút login đổi từ `class="btn-minimal"` sang `class="btn-login"`:

```java
// Cũ
private final By btnLogin = By.cssSelector("button[type='submit'].btn-minimal");

// Mới
private final By btnLogin = By.cssSelector("button[type='submit'].btn-login");
```

---

### 7. Cấu trúc Assert chuẩn

```java
// Kiểm tra điều kiện đúng
Assert.assertTrue(condition, "Mô tả lỗi nếu fail");

// Kiểm tra điều kiện sai
Assert.assertFalse(condition, "Mô tả lỗi nếu fail");

// Kiểm tra bằng nhau
Assert.assertEquals(actual, expected, "Mô tả lỗi nếu fail");

// Kiểm tra không bằng nhau
Assert.assertNotEquals(actual, unexpected, "Mô tả lỗi nếu fail");

// Kiểm tra không null/rỗng
Assert.assertFalse(text.isEmpty(), "Text không được rỗng. Actual: " + text);
```

---

## Lưu ý quan trọng

- **TC22, TC23** (Cart) yêu cầu có sản phẩm trong giỏ hàng trước khi chạy — thêm thủ công hoặc viết thêm helper method.
- **TC32, TC33** (Address) yêu cầu có ít nhất 1 địa chỉ trong tài khoản.
- **TC35, TC36, TC37** (Order) yêu cầu có đơn hàng trong tài khoản, TC36–37 yêu cầu đơn ở trạng thái `pending` hoặc `processing`.
- **TC27** (ChangePassword) — **không** đổi mật khẩu thật vì sẽ ảnh hưởng các TC khác. TC này chỉ test trường hợp nhập sai mật khẩu cũ.
