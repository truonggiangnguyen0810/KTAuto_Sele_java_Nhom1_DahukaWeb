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
        // Giữ nguyên ảnh cũ — chỉ đảm bảo thư mục tồn tại.
        // Mỗi lần chạy tạo report HTML mới theo timestamp nên evidence cũ không bị ghi đè.
        // COMMENT: Giu lai screenshots cu de khong mat anh cua test da pass
        // File screenshotFolder = new File(SCREENSHOT_DIR);
        // if (screenshotFolder.exists()) {
        //     try { FileUtils.cleanDirectory(screenshotFolder); }
        //     catch (IOException e) { System.err.println("Cannot clean screenshots/: " + e.getMessage()); }
        // }
        // screenshotFolder.mkdirs();
        
        // Tao folder screenshots neu chua co
        new File(SCREENSHOT_DIR).mkdirs();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Shop AutoTest Report");
        spark.config().setReportName("Shop AutoTest Report");
        spark.config().setEncoding("UTF-8");
        spark.config().setTimelineEnabled(false);
        spark.config().setOfflineMode(false);
        spark.viewConfigurer().viewOrder()
                .as(new ViewName[]{ViewName.DASHBOARD, ViewName.TEST})
                .apply();

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Project",     "Shop AutoTest");
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("Browser",     "Chrome");
        extent.setSystemInfo("Author",      "QA Team");
    }

    // ----------------------------------------------------------------
    // @BeforeMethod — mở browser + tạo ExtentTest node cho từng TC
    // ----------------------------------------------------------------
    @BeforeMethod
    public void setUp(Method method) {
        Logger.getLogger("org.openqa.selenium").setLevel(Level.SEVERE);

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        // Bypass ngrok browser warning page
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 AutoTest/1.0");
        DriverManager.setDriver(new ChromeDriver(options));
        DriverManager.getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        ExtentTest test = extent.createTest(method.getName());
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
            test.info("Test started")
                .pass("Test PASSED",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(b64).build());

        } else if (result.getStatus() == ITestResult.FAILURE) {
            String b64 = captureScreenBase64("FAILED_" + result.getName());
            test.info("Test started")
                .fail(result.getThrowable(),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(b64).build());

        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip("Test SKIPPED: " +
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
    // captureScreenBase64 — chụp full page, lưu file + trả về base64
    // ----------------------------------------------------------------
    private String captureScreenBase64(String prefix) {
        if (DriverManager.getDriver() == null) return "";

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName  = prefix + "_" + timestamp + ".png";

        try {
            JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();
            js.executeScript("window.scrollTo(0, 0)");
            Thread.sleep(300);

            Long pageHeight = (Long) js.executeScript(
                    "return Math.max(document.body.scrollHeight, document.documentElement.scrollHeight)");
            Long pageWidth = (Long) js.executeScript(
                    "return Math.max(document.body.scrollWidth, document.documentElement.scrollWidth)");

            Dimension original = DriverManager.getDriver().manage().window().getSize();
            DriverManager.getDriver().manage().window()
                    .setSize(new Dimension(pageWidth.intValue(), pageHeight.intValue()));
            Thread.sleep(300);

            byte[] screenshotBytes = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);

            FileUtils.writeByteArrayToFile(new File(SCREENSHOT_DIR + fileName), screenshotBytes);
            DriverManager.getDriver().manage().window().setSize(original);

            return Base64.getEncoder().encodeToString(screenshotBytes);

        } catch (IOException | InterruptedException e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
            return "";
        }
    }
}
