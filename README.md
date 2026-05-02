# DAHUKA AutoTest

Dự án kiểm thử tự động cho website **DAHUKA** — bán máy lọc nước Mutosi.

---

## Công nghệ sử dụng

| Công nghệ | Phiên bản |
|---|---|
| Java | 17 |
| Selenium WebDriver | 4.20.0 |
| TestNG | 7.11.0 |
| ExtentReports | 5.1.1 |
| Maven | 3.x |
| ChromeDriver | tự động (Selenium Manager) |

---

## Cấu trúc dự án

```
dahukatest/
├── src/main/java/
│   ├── common/
│   │   ├── Constant.java           # URL server, tài khoản test
│   │   ├── DriverManager.java      # Quản lý WebDriver (ThreadLocal)
│   │   └── Utilities.java          # Hàm tiện ích (random phone, email...)
│   └── pageobjects/
│       ├── GeneralPage.java        # Base page — header/nav/logout/toast
│       ├── HomePage.java           # Trang chủ
│       ├── LoginPage.java          # /accounts/login/
│       ├── RegisterPage.java       # /account/signup/
│       ├── ForgotPasswordPage.java # /account/public-change-password/
│       ├── CatalogPage.java        # /catalog/
│       ├── ProductDetailPage.java  # /product/<slug>/
│       ├── ComparisonPage.java     # /comparison/
│       ├── WarrantyPage.java       # /warranty/
│       ├── CartPage.java           # /cart/
│       ├── ProfilePage.java        # /account/profile/
│       ├── ChangePasswordPage.java # /account/change-password/
│       ├── AddressPage.java        # /account/addresses/
│       └── OrderPage.java          # /account/purchases/
├── src/test/java/testcases/
│   ├── BaseTest.java               # Setup/teardown + ExtentReports
│   ├── LoginTest.java              # TC01–TC05 (5 TC)
│   ├── RegisterTest.java           # TC06–TC10 (5 TC)
│   ├── ForgotPasswordTest.java     # TC10–TC12 (5 TC)
│   ├── CatalogProductTest.java     # PRO_LIST1–11 (11 TC)
│   ├── DetailProduct.java          # PRO_DETAIL1–7 (7 TC)
│   ├── ComparisonTest.java         # PRO_COM1–14 (14 TC)
│   ├── WarrantyTest.java           # TC15–TC18 (4 TC)
│   ├── CartTest.java               # CART001–040 (18 TC)
│   ├── ProfileTest.java            # PRF001–016 (14 TC)
│   ├── ChangePasswordTest.java     # CPW001–017 (12 TC)
│   ├── AddressTest.java            # TC_DA001–021 (16 TC)
│   └── OrderTest.java              # ORD001–021 (14 TC)
├── evidence/
│   ├── html-reports/               # Báo cáo HTML (tự động tạo theo timestamp)
│   └── screenshots/                # Ảnh chụp màn hình (tự động tạo)
├── testng.xml                      # Cấu hình 125 test cases
└── pom.xml
```

---

## Danh sách Test Cases (125 TC)

### Login (5 TC)
| TC | Mô tả |
|---|---|
| TC01 | Đăng nhập thành công |
| TC02 | Để trống số điện thoại |
| TC03 | Để trống mật khẩu |
| TC04 | Nhập sai mật khẩu |
| TC05 | Tài khoản không tồn tại |

### Register (5 TC)
| TC | Mô tả |
|---|---|
| TC06 | Đăng ký thành công |
| TC07 | SĐT đã tồn tại |
| TC08 | Mật khẩu và xác nhận không khớp |
| TC09 | Để trống các trường bắt buộc |
| TC10 | SĐT không hợp lệ |

### Forgot Password (5 TC)
| TC | Mô tả |
|---|---|
| TC10 | Đổi mật khẩu thành công |
| TC_AUTH016 | SĐT không tồn tại |
| TC11 | Để trống SĐT |
| TC11 | SĐT sai định dạng |
| TC12 | Đặt lại mật khẩu → redirect về login |

### Catalog (11 TC)
| TC | Mô tả |
|---|---|
| PRO_LIST1 | Trang catalog hiển thị danh sách sản phẩm |
| PRO_LIST2 | Lọc theo số lõi lọc |
| PRO_LIST3 | Lọc theo khoảng giá |
| PRO_LIST4 | Kết hợp lọc lõi + giá |
| PRO_LIST5 | Sắp xếp mới nhất |
| PRO_LIST6 | Sắp xếp cũ nhất |
| PRO_LIST7 | Click "Tìm hiểu thêm" → trang chi tiết |
| PRO_LIST8 | Phân trang |
| PRO_LIST9 | Lọc không có kết quả |
| PRO_LIST10 | Click nút giỏ hàng → toast thông báo |
| PRO_LIST11 | Click tìm kiếm → popup giữa màn hình |

### Product Detail (7 TC)
| TC | Mô tả |
|---|---|
| PRO_DETAIL1 | Breadcrumb và tên SP khớp nhau |
| PRO_DETAIL2 | Thông tin đầy đủ (tên, SKU, mô tả, giá) |
| PRO_DETAIL3 | Click thumbnail → ảnh chính thay đổi |
| PRO_DETAIL4 | Thêm vào giỏ hàng → toast thông báo |
| PRO_DETAIL5 | Mua ngay → giỏ hàng tăng đúng 1 |
| PRO_DETAIL6 | Tab Thông số hiển thị đầy đủ |
| PRO_DETAIL7 | Chuyển tab Tính năng / Mô tả chi tiết |

### Comparison (14 TC)
| TC | Mô tả |
|---|---|
| PRO_COM1–14 | Thêm SP, cảnh báo trùng, tối đa 3 SP, xóa, điều hướng, bảng thông số... |

### Warranty (4 TC)
| TC | Mô tả |
|---|---|
| TC15 | Trang tra cứu load thành công |
| TC16 | Tra cứu mã đơn hàng hợp lệ → có kết quả |
| TC17 | Tra cứu mã không tồn tại → không có kết quả |
| TC18 | Để trống → browser validation |

### Cart (18 TC)
| TC | Mô tả |
|---|---|
| CART001–040 | Giỏ trống, thêm SP, tăng/giảm SL, xóa, checkout, cọc, QR... |

### Profile (14 TC)
| TC | Mô tả |
|---|---|
| PRF001 | Trang profile load sau đăng nhập |
| PRF002 | Truy cập khi chưa đăng nhập → redirect |
| PRF004–016 | Cập nhật tên, email, SĐT, giới tính, ngày sinh, điều hướng đổi mật khẩu... |

### Change Password (12 TC)
| TC | Mô tả |
|---|---|
| CPW001–003 | Đổi mật khẩu thành công, đăng nhập mật khẩu mới, mật khẩu cũ không còn hợp lệ |
| CPW004–011 | Sai mật khẩu cũ, không khớp, để trống, trùng cũ, quá ngắn... |
| CPW017 | Session còn hiệu lực sau khi đổi |

### Address (16 TC)
| TC | Mô tả |
|---|---|
| TC_DA001–021 | Xem danh sách, mở form, validation từng trường, thêm/sửa/xóa địa chỉ... |

### Order (14 TC)
| TC | Mô tả |
|---|---|
| ORD001–012 | Xem danh sách, phân trang, không đăng nhập, chi tiết, 404... |
| ORD014 | Hủy đơn với lý do |
| ORD021 | Mua lại đơn đã hoàn thành |

---

## Cấu hình trước khi chạy

Mở `src/main/java/common/Constant.java` và cập nhật:

```java
// URL server Django (localhost hoặc ngrok)
public static final String BASE_URL = "http://127.0.0.1:8000";

// Tài khoản chính — dùng cho hầu hết các TC
public static final String USERNAME = "0xxxxxxxxx";
public static final String PASSWORD = "xxxxxxxxxx";

// Tài khoản phụ — dùng cho TC cần 2 tài khoản (ORD-011)
public static final String USERNAME2 = "0xxxxxxxxx";
public static final String PASSWORD2 = "xxxxxxxxxx";
```

> **Lưu ý nếu dùng ngrok:** URL thay đổi mỗi lần khởi động. Cập nhật `SHOP_URL` trước mỗi lần chạy.

---

## Cách chạy

```bash
# Chạy toàn bộ suite (125 TC)
mvn clean test

# Chạy một test class
mvn clean test -Dtest=LoginTest
mvn clean test -Dtest=OrderTest

# Chạy một TC cụ thể
mvn clean test -Dtest=LoginTest#TC01_LoginSuccess
mvn clean test -Dtest=OrderTest#ORD001_ViewOrderListWithOrders

# Chạy nhiều class cùng lúc
mvn clean test -Dtest="LoginTest,RegisterTest,ProfileTest"
```

---

## Xem báo cáo

Sau khi chạy xong, báo cáo HTML được tạo tự động tại:

```
evidence/html-reports/TestReport_yyyyMMdd_HHmmss.html
```

Maven tự động mở file mới nhất sau khi test xong (Windows).

**Nội dung báo cáo:**
- Dashboard: tổng quan PASS/FAIL/SKIP
- Tab TEST: từng TC với tên dễ đọc, phân nhóm theo module (category)
- Mỗi TC FAIL: hiển thị URL tại thời điểm fail + stack trace + ảnh chụp màn hình
- Mỗi TC PASS: ảnh chụp màn hình trạng thái cuối

---

## Lưu ý quan trọng khi chạy

| Module | Điều kiện tiên quyết |
|---|---|
| CartTest (CART022+) | Cần có sản phẩm trong giỏ hàng |
| AddressTest (TC_DA016+) | Cần có ít nhất 1 địa chỉ trong tài khoản |
| OrderTest (ORD008+) | Cần có đơn hàng trong tài khoản |
| OrderTest (ORD014) | Cần có đơn ở trạng thái `pending` hoặc `processing` |
| OrderTest (ORD010, ORD021) | Cần có đơn ở trạng thái `completed` |
| OrderTest (ORD011) | Tài khoản phụ (`USERNAME2`) cần có đơn hàng |
| ChangePasswordTest (CPW001–003, CPW017) | Chạy tuần tự — tự đổi lại mật khẩu sau khi test |

---

## Cấu trúc URL thực tế (Django backend)

| Trang | URL |
|---|---|
| Đăng nhập | `/accounts/login/` |
| Đăng ký | `/account/signup/` |
| Đổi mật khẩu (public) | `/account/public-change-password/` |
| Catalog | `/catalog/` |
| Chi tiết sản phẩm | `/product/<slug>/` |
| So sánh | `/comparison/` |
| Bảo hành | `/warranty/` |
| Giỏ hàng | `/cart/` |
| Profile | `/account/profile/` |
| Đổi mật khẩu (đã đăng nhập) | `/account/change-password/` |
| Sổ địa chỉ | `/account/addresses/` |
| Quản lý đơn hàng | `/account/purchases/` |
| Chi tiết đơn hàng | `/account/purchases/<id>/` |
