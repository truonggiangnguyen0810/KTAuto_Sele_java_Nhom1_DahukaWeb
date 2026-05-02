package testcases;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.aventstack.extentreports.reporter.configuration.ViewName;
import common.DriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BaseTest {

    protected static ExtentReports extent;
    protected static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private static final String SUITE_TIMESTAMP =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

    private static final String REPORT_DIR     = "evidence/html-reports/";
    private static final String SCREENSHOT_DIR = "evidence/screenshots/";

    protected void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    // ----------------------------------------------------------------
    // @BeforeSuite — khởi tạo ExtentReports một lần cho cả suite
    // ----------------------------------------------------------------
    @BeforeSuite
    public void initReport() {
        String reportPath = REPORT_DIR + "TestReport_" + SUITE_TIMESTAMP + ".html";

        new File(REPORT_DIR).mkdirs();
        new File(SCREENSHOT_DIR).mkdirs();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("DAHUKA AutoTest Report");
        spark.config().setReportName("DAHUKA AutoTest Report");
        spark.config().setEncoding("UTF-8");
        spark.config().setTimelineEnabled(false);
        spark.config().setOfflineMode(false);
        spark.viewConfigurer().viewOrder()
                .as(new ViewName[]{ViewName.DASHBOARD, ViewName.TEST})
                .apply();

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Project",     "DAHUKA AutoTest");
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Browser",     "Chrome");
        extent.setSystemInfo("Author",      "QA Team");
        extent.setSystemInfo("URL",         common.Constant.BASE_URL);
    }

    // ----------------------------------------------------------------
    // @BeforeMethod — mở browser + tạo ExtentTest node cho từng TC
    // ----------------------------------------------------------------
    @BeforeMethod
    public void setUp(Method method) {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 AutoTest/1.0");
        DriverManager.setDriver(new ChromeDriver(options));
        DriverManager.getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Tên TC hiển thị trong report: "PRF-001: Xem trang profile..."
        String displayName = formatTestName(method.getName());
        // Category = tên class (LoginTest, ProfileTest...)
        String category = method.getDeclaringClass().getSimpleName()
                .replace("Test", "").replace("test", "");

        ExtentTest test = extent.createTest(displayName)
                .assignCategory(category);
        extentTest.set(test);
    }

    // ----------------------------------------------------------------
    // @AfterMethod — ghi kết quả + chụp ảnh vào report
    // ----------------------------------------------------------------
    @AfterMethod
    public void tearDown(ITestResult result) {
        ExtentTest test = extentTest.get();

        if (result.getStatus() == ITestResult.SUCCESS) {
            String b64 = captureScreenBase64("PASSED_" + result.getName());
            if (!b64.isEmpty()) {
                test.pass("PASSED",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(b64).build());
            } else {
                test.pass("PASSED");
            }

        } else if (result.getStatus() == ITestResult.FAILURE) {
            String b64 = captureScreenBase64("FAILED_" + result.getName());
            // Ghi URL tại thời điểm fail
            try {
                String failUrl = DriverManager.getDriver() != null
                        ? DriverManager.getDriver().getCurrentUrl() : "N/A";
                test.info("URL khi fail: " + failUrl);
            } catch (Exception ignored) {}

            if (!b64.isEmpty()) {
                test.fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(b64).build());
            } else {
                test.fail(result.getThrowable());
            }

        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("SKIPPED: " +
                    (result.getThrowable() != null ? result.getThrowable().getMessage() : ""));
        }

        DriverManager.quitDriver();
    }

    // ----------------------------------------------------------------
    // @AfterSuite — flush report ra file HTML
    // ----------------------------------------------------------------
    @AfterSuite
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    // ----------------------------------------------------------------
    // formatTestName — chuyển method name thành tên dễ đọc
    // VD: "PRF001_ProfilePageLoadsAfterLogin" → "PRF-001: Profile Page Loads After Login"
    //     "TC01_LoginSuccess"                 → "TC-01: Login Success"
    //     "ORD001_ViewOrderListWithOrders"    → "ORD-001: View Order List With Orders"
    // ----------------------------------------------------------------
    private String formatTestName(String methodName) {
        // Tách phần prefix (TC01, PRF001, ORD001...) và phần mô tả
        // Pattern: [A-Z]+\d+ _ Description
        String[] parts = methodName.split("_", 2);
        if (parts.length < 2) return methodName;

        String prefix = parts[0]; // VD: "PRF001", "TC01", "ORD001"
        String desc   = parts[1]; // VD: "ProfilePageLoadsAfterLogin"

        // Thêm dấu - vào prefix: "PRF001" → "PRF-001"
        String formattedPrefix = prefix.replaceAll("([A-Za-z]+)(\\d+)", "$1-$2");

        // Tách camelCase thành từ: "ProfilePageLoadsAfterLogin" → "Profile Page Loads After Login"
        String formattedDesc = desc
                .replaceAll("([A-Z])", " $1")
                .replaceAll("_", " ")
                .trim();

        return formattedPrefix + ": " + formattedDesc;
    }

    // ----------------------------------------------------------------
    // captureScreenBase64 — chụp screenshot, lưu file + trả về base64
    // An toàn hơn: không resize window (tránh layout vỡ)
    // ----------------------------------------------------------------
    private String captureScreenBase64(String prefix) {
        if (DriverManager.getDriver() == null) return "";

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName  = prefix + "_" + timestamp + ".png";

        try {
            // Scroll về đầu trang trước khi chụp
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript("window.scrollTo(0, 0)");
            Thread.sleep(200);

            byte[] screenshotBytes = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);

            FileUtils.writeByteArrayToFile(new File(SCREENSHOT_DIR + fileName), screenshotBytes);

            return Base64.getEncoder().encodeToString(screenshotBytes);

        } catch (IOException | InterruptedException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
            return "";
        } catch (Exception e) {
            // Driver có thể đã bị đóng hoặc trang không load được
            System.err.println("Screenshot skipped: " + e.getMessage());
            return "";
        }
    }
}
