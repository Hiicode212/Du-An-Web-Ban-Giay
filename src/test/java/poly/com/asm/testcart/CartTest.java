package poly.com.asm.testcart;

import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import poly.com.asm.utils.ExcelUtils;

public class CartTest {
    WebDriver driver;
    WebDriverWait wait;
    String excelPath = "src/test/resources/TestCartData.xlsx";

    @BeforeClass
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        // 🔐 Login với xử lý anti-interception
        driver.get("http://localhost:8080/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("admin");
        driver.findElement(By.name("password")).sendKeys("123");

        WebElement btnLogin = driver.findElement(By.xpath("//button[contains(text(),'Đăng Nhập')]"));
        // Sử dụng Javascript để click tránh bị che khuất
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btnLogin);
        
        wait.until(ExpectedConditions.urlContains("/home/index"));
    }

    @DataProvider(name = "cartData")
    public Object[][] dataProvider() throws Exception {
        return ExcelUtils.getCartTableArray(excelPath, "Sheet1");
    }

    @Test(dataProvider = "cartData")
    public void testAddToCart(String productName, String qty, String size, String expected, int rowNum) {
        String actualResult = "";
        String status = "FAIL";

        try {
            driver.get("http://localhost:8080/home/index");
            
            // 1. TÌM SẢN PHẨM: Dùng XPath linh hoạt hơn (chấp nhận cả h5, h6, div, span)
            String productXpath = "//*[self::h5 or self::h6 or self::div][contains(normalize-space(.), '" + productName.trim() + "')]/ancestor::a";
            
            // Cuộn trang từ từ để tìm sản phẩm (tránh lỗi lười load của trình duyệt)
            WebElement productElement = null;
            for(int i=0; i<3; i++) { // Thử cuộn 3 lần
                try {
                    productElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(productXpath)));
                    break;
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("window.scrollBy(0,500)");
                    Thread.sleep(500);
                }
            }

            // Click bằng Javascript để chắc chắn không bị che khuất
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", productElement);
            Thread.sleep(500);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", productElement);

            // 2. CHỌN SIZE (Sửa lỗi không tìm thấy label size)
            WebElement sizeInput = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//input[@value='" + size.trim() + "']")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sizeInput);

            // 3. NHẬP SỐ LƯỢNG & THÊM
            WebElement txtQty = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("quantity")));
            txtQty.clear();
            txtQty.sendKeys(qty);

            driver.findElement(By.id("btnAddToCart")).click();

            // 4. KIỂM TRA KẾT QUẢ
            Thread.sleep(2000);
            String badge = driver.findElement(By.id("cart-badge")).getText().trim();
            int count = badge.isEmpty() ? 0 : Integer.parseInt(badge);

            if (expected.equalsIgnoreCase("Success") && count > 0) {
                status = "PASS";
                actualResult = "Thêm thành công. Giỏ: " + count;
            } else if (expected.equalsIgnoreCase("Error") && count == 0) {
                status = "PASS";
                actualResult = "Lỗi đúng như mong đợi";
            } else {
                actualResult = "Kết quả không khớp. Giỏ: " + count;
            }

        } catch (Exception e) {
            actualResult = "Lỗi: " + e.getMessage();
        } finally {
            try {
                ExcelUtils.setCellData(excelPath, actualResult, status, rowNum);
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}