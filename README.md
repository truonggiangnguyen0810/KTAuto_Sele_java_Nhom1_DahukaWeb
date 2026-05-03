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
│   │   ├── Constant.java           # BASE_URL, tài khoản test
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
│   ├── CatalogProductTest.java     # PRO_LIST1–10 (10 TC)
│   ├── DetailProduct.java          # PRO_DETAIL1–7 (7 TC)
│   ├── ComparisonTest.java         # PRO_COM1–14 (14 TC)
│   ├── WarrantyTest.java           # TC15–TC18 (4 TC)
│   ├── CartTest.java               # CART001–040 (18 TC)
│   ├── ProfileTest.java            # PRF001–016 (15 TC)
│   ├── ChangePasswordTest.java     # CPW001–017 (12 TC)
│   ├── AddressTest.java            # TC_DA001–021 (16 TC)
│   └── OrderTest.java              # ORD001–021 (14 TC)
├── evidence/
│   ├── html-reports/               # Báo cáo HTML (tự động tạo theo timestamp)
│   └── screenshots/                # Ảnh chụp màn hình (tự động tạo)
├── testng.xml                      # Cấu hình 124 test cases
└── pom.xml
```

---

## Danh sách Test Cases (124 TC)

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

### Catalog (10 TC)
| TC | Mô tả |
|---|---|
| PRO_LIST1 | Trang catalog hiển thị danh sách sản phẩm |
| PRO_LIST2 | Lọc theo số lõi lọc |
| PRO_LIST3 | Lọc theo khoảng giá |
| PRO_LIST4 | Sắp xếp mới nhất |
| PRO_LIST5 | Sắp xếp cũ nhất |
| PRO_LIST6 | Click "Tìm hiểu thêm" → trang chi tiết |
| PRO_LIST7 | Phân trang |
| PRO_LIST8 | Lọc không có kết quả |
| PRO_LIST9 | Click nút giỏ hàng → toast thông báo |
| PRO_LIST10 | Click tìm kiếm → popup giữa màn hình |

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
| PRO_COM1 | Thêm SP vào danh sách so sánh |
| PRO_COM2 | Thêm SP đã có → cảnh báo trùng |
| PRO_COM3 | Thêm SP thứ 2 → nút So sánh ngay được kích hoạt |
| PRO_COM4 | Đủ 3 SP → cảnh báo khi thêm SP thứ 4 |
| PRO_COM5 | Xóa tất cả → thanh so sánh biến mất |
| PRO_COM6 | Điều hướng đến trang so sánh |
| PRO_COM7 | Nút Thay đổi mở modal và thay thế SP |
| PRO_COM8 | Nút Thêm SP mở modal và thêm vào so sánh |
| PRO_COM9 | Bảng so sánh đủ 7 thông số kỹ thuật |
| PRO_COM10 | Xóa SP khỏi bảng bằng nút X |
| PRO_COM11 | Thông tin SP trang so sánh khớp với catalog |
| PRO_COM12 | Xóa hết tất cả SP khỏi bảng |
| PRO_COM13 | Modal không hiển thị SP đã có trong bảng |
| PRO_COM14 | Click Mua ngay từ bảng so sánh |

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
| CART001 | Hiển thị giỏ hàng trống |
| CART003 | Thêm sản phẩm vào giỏ |
| CART004 | Thêm SP đã có → tăng số lượng |
| CART006 | Tăng số lượng SP |
| CART008 | Giảm số lượng SP |
| CART010 | Xóa SP đã chọn (bulk delete) |
| CART011 | Hủy xóa SP đã chọn |
| CART012 | Xóa từng SP |
| CART014 | Giỏ trống → chặn checkout |
| CART015 | Checkout với SP đã chọn |
| CART018 | Tăng tiền cọc |
| CART019 | Giảm tiền cọc |
| CART020 | Giới hạn tối đa 50% tiền cọc |
| CART021 | Giới hạn tối thiểu 10% tiền cọc |
| CART023 | Truyền dữ liệu cọc sang checkout |
| CART024 | Hiển thị QR và hoàn tất đơn hàng |
| CART039 | Chưa đăng nhập → không thể checkout |
| CART040 | Chưa đăng nhập có địa chỉ → có thể checkout |

### Profile (15 TC)
| TC | Mô tả |
|---|---|
| PRF001 | Trang profile load sau đăng nhập |
| PRF002 | Truy cập khi chưa đăng nhập → redirect |
| PRF004 | Cập nhật họ tên thành công |
| PRF005 | Cập nhật email hợp lệ |
| PRF006 | Cập nhật email sai định dạng *(FAIL — bug: không validate)* |
| PRF007 | Cập nhật số điện thoại |
| PRF008 | Cập nhật giới tính |
| PRF009 | Để trống Họ và Tên → lưu thành công |
| PRF010 | Cập nhật ngày sinh hợp lệ |
| PRF011 | Cập nhật ngày sinh tương lai (edge case) |
| PRF013 | Lưu mà không thay đổi gì |
| PRF014 | Họ tên với ký tự đặc biệt |
| PRF015 | Họ tên vượt quá 150 ký tự *(FAIL — bug: không validate)* |
| PRF016 | Click link Cập nhật mật khẩu |

### Change Password (12 TC)
| TC | Mô tả |
|---|---|
| CPW001 | Đổi mật khẩu thành công *(tự cleanup bằng try/finally)* |
| CPW002 | Đăng nhập bằng mật khẩu mới *(tự cleanup)* |
| CPW003 | Mật khẩu cũ không còn hợp lệ *(tự cleanup)* |
| CPW004 | Nhập sai mật khẩu cũ |
| CPW005 | Mật khẩu mới và xác nhận không khớp |
| CPW006 | Để trống mật khẩu cũ |
| CPW007 | Để trống mật khẩu mới |
| CPW008 | Để trống xác nhận mật khẩu |
| CPW009 | Để trống tất cả 3 trường |
| CPW010 | Mật khẩu mới trùng với mật khẩu cũ |
| CPW011 | Mật khẩu mới ít hơn 6 ký tự |
| CPW017 | Session còn hiệu lực sau khi đổi *(tự cleanup)* |

### Address (16 TC)
| TC | Mô tả |
|---|---|
| TC_DA001 | Hiển thị danh sách địa chỉ |
| TC_DA003 | Mở form thêm địa chỉ |
| TC_DA004 | Thiếu họ tên → lỗi validation |
| TC_DA005 | Thiếu số điện thoại → lỗi validation |
| TC_DA006 | SĐT sai định dạng → lỗi validation |
| TC_DA007 | Thiếu Tỉnh/Thành phố → lỗi validation |
| TC_DA008 | Thiếu Quận/Huyện → lỗi validation |
| TC_DA009 | Thiếu Phường/Xã → lỗi validation |
| TC_DA010 | Thiếu địa chỉ chi tiết → lỗi validation |
| TC_DA012 | Thêm địa chỉ và đặt làm mặc định |
| TC_DA013 | Đóng popup không lưu |
| TC_DA016 | Sửa địa chỉ với trường bắt buộc trống |
| TC_DA018 | Sửa địa chỉ thành công |
| TC_DA019 | Đóng popup sửa không lưu |
| TC_DA020 | Hủy xóa địa chỉ |
| TC_DA021 | Xóa địa chỉ thành công |

### Order (14 TC)
| TC | Mô tả |
|---|---|
| ORD001 | Xem danh sách đơn hàng khi có đơn |
| ORD002 | Xem danh sách khi chưa có đơn |
| ORD003 | Truy cập khi chưa đăng nhập → redirect |
| ORD004 | Phân trang khi có > 5 đơn |
| ORD005 | Nút Hủy đơn chỉ hiển thị đúng trạng thái |
| ORD006 | Nút Mua lại hiển thị trên tất cả đơn |
| ORD007 | Đơn hàng sắp xếp theo thời gian mới nhất |
| ORD008 | Xem chi tiết đơn hàng hợp lệ |
| ORD009 | Thanh trạng thái hiển thị đúng |
| ORD010 | Nút Hủy ẩn khi đơn đã hoàn thành |
| ORD011 | Truy cập đơn của người khác → 404 |
| ORD012 | Truy cập đơn ID không tồn tại → 404 |
| ORD014 | Hủy đơn với lý do hợp lệ |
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

> **Lưu ý nếu dùng ngrok:** URL thay đổi mỗi lần khởi động. Cập nhật `BASE_URL` trước mỗi lần chạy.

---

## Cách chạy

```bash
# Chạy toàn bộ suite (124 TC)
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
| CartTest (CART003+) | Cần đăng nhập, một số TC tự thêm SP vào giỏ |
| AddressTest (TC_DA012+) | Cần có ít nhất 1 địa chỉ trong tài khoản |
| OrderTest (ORD008+) | Cần có đơn hàng trong tài khoản |
| OrderTest (ORD014) | Cần có đơn ở trạng thái `pending` hoặc `processing` |
| OrderTest (ORD010, ORD021) | Cần có đơn ở trạng thái `completed` |
| OrderTest (ORD011) | Tài khoản phụ (`USERNAME2`) cần có đơn hàng |
| ChangePasswordTest (CPW001–003, CPW017) | Tự cleanup bằng `try/finally` — mật khẩu luôn được đổi lại về `PASSWORD` |
| PRF006, PRF015 | TC này được thiết kế để **FAIL** (ghi nhận bug) |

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
