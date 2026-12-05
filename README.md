# Appium TestNG Mobile Automation Framework

Tài liệu bàn giao (Handover) dành cho **người mới** tiếp nhận dự án.
Framework kiểm thử tự động mobile (Android / iOS) xây dựng trên **Appium 2 + TestNG 7 + Java 21**, hỗ trợ **Page Object Model**, **Data-Driven Testing**, **chạy song song**, **Allure Report**.

---

## 📋 Mục lục

1. [Tổng quan kiến trúc](#-tổng-quan-kiến-trúc)
2. [Yêu cầu môi trường](#-yêu-cầu-môi-trường)
3. [Cài đặt từ đầu (Onboarding)](#-cài-đặt-từ-đầu-onboarding)
4. [Cấu trúc thư mục](#-cấu-trúc-thư-mục)
5. [Cấu hình](#-cấu-hình)
6. [Cách chạy test](#-cách-chạy-test)
7. [Cách viết test mới](#-cách-viết-test-mới)
8. [Test Data (DDT)](#-test-data-ddt)
9. [Báo cáo Allure](#-báo-cáo-allure)
10. [Logging & Debug](#-logging--debug)
11. [Troubleshooting](#-troubleshooting)

---

## 🏗️ Tổng quan kiến trúc

Framework tổ chức theo **Clean Architecture** — mỗi tầng chỉ phụ thuộc vào tầng bên dưới, không bao giờ ngược lại:

```
┌──────────────────────────────────────────────────────────────────┐
│  tests/      LoginTest, MenuTest      → kịch bản + ASSERT         │  "nói gì cần kiểm tra"
└───────────────┬──────────────────────────────────────────────────┘
                ▼
┌──────────────────────────────────────────────────────────────────┐
│  flows/      LoginFlow, DataSetupFlow → use case nghiệp vụ        │  "người dùng làm gì"
│  data/       TestData, UserCredentials → dữ liệu nghiệp vụ        │
└───────────────┬──────────────────────────────────────────────────┘
                ▼
┌──────────────────────────────────────────────────────────────────┐
│  screens/    BasePage, LoginPage, MenuPage, ConfigPage            │  "màn hình có gì"
│              locator + action nguyên tử + state query (KHÔNG assert)│
└───────────────┬──────────────────────────────────────────────────┘
                ▼
┌──────────────────────────────────────────────────────────────────┐
│  com.automation.core  (src/main — KHÔNG biết gì về app Taurus)    │  "làm thế nào"
│   config/    ConfigData, PropertiesHelpers                        │
│   driver/    DriverFactory, DriverManager, AppiumServerManager,   │
│              DeviceOptions, Platform                              │
│   ui/        MobileUI (action + wait), UiAssert (assertion)       │
│   reporting/ AllureManager, AllureScreenshotListener, CaptureHelpers│
│   utils/     LogUtils, JsonHelpers, ExcelHelpers, ...             │
└──────────────────────────────────────────────────────────────────┘
  base/BaseTest + listeners/TestListener: chỉ nối vòng đời TestNG vào core.
```

**Quy tắc phụ thuộc:**

| Tầng | Được dùng | KHÔNG được |
|---|---|---|
| `core` | Appium/Selenium/Allure/TestNG | import bất kỳ class nào trong `com.automation.taurus` |
| `screens` | `core.ui.MobileUI` | assert, gọi screen khác ngoài việc trả về screen đích khi điều hướng |
| `flows` | `screens`, `data` | assert (chỉ được fail-fast khi precondition hỏng) |
| `tests` | `flows`, `screens` (state query), `data` | hard-code locator / test data |

**Các điểm thiết kế quan trọng:**

| Mục | Vị trí | Ghi chú |
|---|---|---|
| Driver per-thread | [DriverManager.java](src/main/java/com/automation/core/driver/DriverManager.java) | `ThreadLocal<AppiumDriver>` — bắt buộc khi chạy parallel |
| Khởi tạo driver | [DriverFactory.java](src/main/java/com/automation/core/driver/DriverFactory.java) + [AppiumServerManager.java](src/main/java/com/automation/core/driver/AppiumServerManager.java) | [BaseTest.java](src/test/java/com/automation/taurus/base/BaseTest.java) chỉ map parameter suite → `DeviceOptions` |
| Reusable actions | [MobileUI.java](src/main/java/com/automation/core/ui/MobileUI.java) | Mọi click/sendKeys phải đi qua đây để có wait + log + `@Step` |
| Screenshot Allure | [AllureScreenshotListener.java](src/main/java/com/automation/core/reporting/AllureScreenshotListener.java) | Đăng ký qua `META-INF/services`, tôn trọng `SCREENSHOT_PASS/FAIL` |
| Cấu hình tập trung | [config.properties](src/test/resources/configs/config.properties) → [ConfigData.java](src/main/java/com/automation/core/config/ConfigData.java) | Đọc 1 lần, dùng hằng số |
| Test data | [data.json](src/test/resources/test_data/data.json) → [TestData.java](src/test/java/com/automation/taurus/data/TestData.java) | Không hard-code credential trong test |

---

## ✅ Yêu cầu môi trường

| Tool | Version | Biến môi trường cần set |
|------|---------|-------------------------|
| JDK | **21+** | `JAVA_HOME` |
| Maven | **3.8+** | `MAVEN_HOME`, thêm vào `PATH` |
| Node.js | 18+ | (cài Appium) |
| Appium Server | **2.x** | `npm i -g appium` |
| Appium Driver | UiAutomator2 (Android) / XCUITest (iOS) | `appium driver install uiautomator2` |
| Android SDK | mới nhất | `ANDROID_HOME`, `platform-tools` trong `PATH` |
| Allure CLI | 2.x | dùng để xem report |
| IDE | IntelliJ IDEA (khuyến nghị) | Cài plugin **Lombok** + **TestNG** |

> ⚠️ Project dùng **Lombok** → IntelliJ phải bật `Settings > Build > Compiler > Annotation Processors > Enable annotation processing`.

---

## 🚀 Cài đặt từ đầu (Onboarding)

### Bước 1. Clone & mở project
```bash
git clone <repo-url>
cd appium_testng_sample
```
Mở bằng IntelliJ → **Open project (Maven)** → đợi index xong.

### Bước 2. Cài Appium + driver
```bash
npm install -g appium
appium driver install uiautomator2
appium driver install xcuitest      # chỉ khi test iOS
appium-doctor --android              # kiểm tra môi trường
```

### Bước 3. Chuẩn bị thiết bị / emulator Android
```bash
adb devices                          # phải thấy device hoặc emulator-5554
```
- Nếu dùng emulator: mở Android Studio → Device Manager → start emulator (vd. `Pixel_9_Pro_XL`).
- Lấy đúng `udid` (cột đầu tiên của `adb devices`).

### Bước 4. Bỏ APK vào `src/test/resources/apps/`
Theo cấu hình mặc định trong [device.json](src/test/resources/configs/device.json):
```
src/test/resources/apps/taurus_flutter_app_android_release.apk
```
> Nếu app đã cài sẵn trên thiết bị, có thể bỏ qua bước này và để `noReset=true` trong suite XML.

### Bước 5. Chỉnh suite XML cho khớp máy bạn
Mở [SuiteLoginTest.xml](src/test/resources/suites/SuiteLoginTest.xml) → sửa:
```xml
<parameter name="deviceName" value="pixel9"/>
<parameter name="udid"       value="emulator-5554"/>
<parameter name="port"       value="9000"/>
```

### Bước 6. Build & smoke test
```bash
mvn clean compile                    # kiểm tra build
mvn clean test                       # chạy suite mặc định
```

### Bước 7. Xem Allure Report
```bash
allure serve target/allure-results
```

---

## 📁 Cấu trúc thư mục

```
appium_testng_sample/
├── pom.xml                           # Khai báo dependency + Surefire plugin
├── README.md
├── exports/                          # Output runtime (auto-clean trước mỗi suite)
│   ├── logs/                         # Log4j2 file logs
│   ├── screenshots/                  # Ảnh chụp khi test fail/pass
│   └── videos/                       # Screen recording (.mp4)
└── src/
    ├── main/
    │   ├── java/com/automation/core/         # ── CORE: tái sử dụng cho mọi app ──
    │   │   ├── config/
    │   │   │   ├── ConfigData.java           # Hằng số typed đọc từ config.properties
    │   │   │   └── PropertiesHelpers.java    # Đọc/ghi .properties
    │   │   ├── driver/
    │   │   │   ├── Platform.java             # ANDROID / IOS
    │   │   │   ├── DeviceOptions.java        # record mô tả device + Appium endpoint
    │   │   │   ├── DriverFactory.java        # DeviceOptions → AndroidDriver / IOSDriver
    │   │   │   ├── DriverManager.java        # ThreadLocal AppiumDriver
    │   │   │   └── AppiumServerManager.java  # Start/stop Appium server local per thread
    │   │   ├── ui/
    │   │   │   ├── MobileUI.java             # Action + gesture + explicit wait
    │   │   │   └── UiAssert.java             # Assertion trên element
    │   │   ├── reporting/
    │   │   │   ├── AllureManager.java        # Attach text/screenshot vào Allure
    │   │   │   ├── AllureScreenshotListener.java # Allure SPI: screenshot cuối mỗi test
    │   │   │   └── CaptureHelpers.java       # Screenshot file + quay video
    │   │   └── utils/                        # LogUtils, JsonHelpers, ExcelHelpers,
    │   │                                     # DateUtils, SystemHelpers, FileCleanupHelper
    │   └── resources/                        # log4j2.properties, META-INF/services
    └── test/
        ├── java/com/automation/taurus/       # ── APP TAURUS ──
        │   ├── base/BaseTest.java            # Nối TestNG lifecycle → core (không locator)
        │   ├── listeners/TestListener.java   # Screenshot/video/log mỗi test
        │   ├── data/                         # TestData, UserCredentials, DataProviderFactory
        │   ├── screens/                      # Screen Object: BasePage, LoginPage, MenuPage, ConfigPage
        │   ├── flows/                        # Use case: LoginFlow, DataSetupFlow
        │   └── tests/                        # LoginTest, MenuTest
        └── resources/
            ├── apps/                         # APK / IPA
            ├── configs/
            │   ├── config.properties         # Cấu hình framework
            │   └── device.json               # Capabilities theo device
            ├── suites/                       # TestNG suite XML
            │   ├── SuiteLoginTest.xml
            │   └── SuiteMenuPage.xml
            └── test_data/                    # data.json, data.xlsx, ...
```

---

## ⚙️ Cấu hình

### 1. [config.properties](src/test/resources/configs/config.properties) — cấu hình framework

```properties
APPIUM_DRIVER_LOCAL_SERVICE = true     # true = framework tự start Appium server
TIMEOUT_SERVICE              = 60      # timeout chờ Appium server (giây)
TIMEOUT_EXPLICIT_DEFAULT     = 10      # explicit wait mặc định (giây)
STEP_ACTION_TIMEOUT          = 1       # delay trước mỗi action (giây)

SCREENSHOT_FAIL  = true                # chụp khi fail
SCREENSHOT_PASS  = true                # chụp khi pass
SCREENSHOT_ALL   = true                # chụp sau MỖI action
SCREENSHOT_PATH  = exports/screenshots
RECORD_VIDEO     = false               # bật/tắt quay video
RECORD_VIDEO_PATH= exports/videos

JSON_CONFIG_FILE_PATH = src/test/resources/configs/device.json
JSON_DATA_FILE_PATH   = src/test/resources/test_data/data.json
EXCEL_DATA_FILE_PATH  = src/test/resources/test_data/data.xlsx
```

> Khi sửa file này, không cần build lại — `ConfigData` đọc lúc runtime.

### 2. [device.json](src/test/resources/configs/device.json) — profile thiết bị

Khai báo theo `platforms.<android|ios>.devices.<key>`. Ví dụ chạy trên `pixel9`:
```xml
<parameter name="deviceName" value="pixel9"/>
```
→ Framework sẽ tra ngược ra `Pixel_9_Pro_XL`, version 16, automation `UiAutomator2`, APK path...

### 3. Suite XML — chọn test set & truyền tham số runtime

Ví dụ [SuiteLoginTest.xml](src/test/resources/suites/SuiteLoginTest.xml):
```xml
<parameter name="platformName"    value="Android"/>
<parameter name="platformVersion" value="16"/>
<parameter name="deviceName"      value="pixel9"/>
<parameter name="udid"            value="emulator-5554"/>
<parameter name="port"            value="9000"/>
<parameter name="systemPort"      value="9201"/>
<parameter name="noReset"         value="true"/>
```

---

## ▶️ Cách chạy test

### Chạy suite mặc định (cấu hình trong [pom.xml](pom.xml))
```bash
mvn clean test
```

### Chạy 1 suite cụ thể
```bash
mvn clean test -Dsuite=SuiteMenuPage      # tên file trong src/test/resources/suites/ (không cần .xml)
```

### Chạy 1 test class
```bash
mvn test -Dtest=LoginTest
```

### Chạy 1 test method
```bash
mvn test -Dtest=LoginTest#testLoginSuccess
```

### Override parameter từ CLI (CI/CD)
```bash
mvn clean test -DdeviceName=pixel9 -Dport=9000 -Dudid=emulator-5554
```

### Chạy song song nhiều device

Dùng `parallel="tests"` + `thread-count`:
```xml
<suite name="Parallel" parallel="tests" thread-count="2">
    <test name="Pixel9">
        <parameter name="deviceName" value="pixel9"/>
        <parameter name="port"       value="9000"/>
        <parameter name="systemPort" value="9201"/>
        <classes><class name="com.automation.taurus.tests.LoginTest"/></classes>
    </test>
    <test name="Pixel8">
        <parameter name="deviceName" value="pixel8"/>
        <parameter name="port"       value="9100"/>
        <parameter name="systemPort" value="9202"/>
        <classes><class name="com.automation.taurus.tests.LoginTest"/></classes>
    </test>
</suite>
```
> ⚠️ Mỗi thread phải có `port` + `systemPort` riêng để không xung đột.

---

## ✏️ Cách viết test mới

### Bước 1. Tạo Screen Object trong `screens/`

```java
public class CartPage extends BasePage {          // BasePage đã initElements

    @AndroidFindBy(accessibility = "btn_checkout")
    @iOSXCUITFindBy(accessibility = "btn_checkout")
    private WebElement btnCheckout;

    @AndroidFindBy(accessibility = "Order placed")
    private WebElement orderPlacedLabel;

    @Step("Bấm nút Checkout")
    public CartPage tapCheckout() {               // action nguyên tử
        MobileUI.clickElement(btnCheckout);
        return this;
    }

    public boolean isOrderPlaced() {              // state query — KHÔNG assert
        return isVisibleWithinTimeout(orderPlacedLabel);
    }
}
```

**Lưu ý:**
- Mọi tương tác element phải đi qua [MobileUI.java](src/main/java/com/automation/core/ui/MobileUI.java) (đã có wait + log + `@Step`).
- KHÔNG gọi trực tiếp `element.click()` / `element.sendKeys()` trong Screen, KHÔNG assert trong Screen.
- Dùng `@AndroidFindBy` / `@iOSXCUITFindBy` cho cross-platform.

### Bước 2. (Tuỳ chọn) Gom thao tác thành Flow trong `flows/`

Khi một chuỗi thao tác được nhiều test dùng lại (login, chuẩn bị dữ liệu…):
```java
public final class CheckoutFlow {
    @Step("Checkout giỏ hàng")
    public static CartPage checkout() {
        return new CartPage().tapCheckout();
    }
}
```

### Bước 3. Thêm test data vào [data.json](src/test/resources/test_data/data.json) + getter trong [TestData.java](src/test/java/com/automation/taurus/data/TestData.java)

### Bước 4. Tạo Test Class trong `tests/`

```java
@Epic("Mobile App")
@Feature("Cart")
public class CartTest extends BaseTest {          // TestListener đã gắn sẵn ở BaseTest

    @Test(description = "TC01 — Checkout thành công")
    @Story("Checkout")
    @Severity(SeverityLevel.CRITICAL)
    public void testCheckoutSuccess() {
        LoginFlow.loginAs(TestData.validUser());          // Arrange
        CartPage cart = CheckoutFlow.checkout();          // Act
        assertTrue(cart.isOrderPlaced(), "Order was not placed");   // Assert
    }
}
```

### Bước 5. Khai báo class vào suite XML

```xml
<test name="Cart Test">
    <classes>
        <class name="com.automation.taurus.tests.CartTest"/>
    </classes>
</test>
```

### Bước 6. Build & chạy
```bash
mvn clean test -Dtest=CartTest
```

---

## 📊 Test Data (DDT)

### Cách 1 — JSON
```java
UserCredentials user = TestData.validUser();          // typed, đọc từ data.json
String raw = JsonHelpers.getValueJsonObject("users", "valid", "username");  // truy cập thô
```

### Cách 2 — Excel + DataProvider
```java
@DataProvider(name = "loginData")
public Object[][] loginData() {
    return new ExcelHelpers().getExcelData(ConfigData.EXCEL_DATA_FILE_PATH, "Login");
}

@Test(dataProvider = "loginData")
public void testLogin(String username, String password) { ... }
```

### Cách 3 — Excel Hashtable (truy cập theo tên cột)
```java
@DataProvider(name = "loginHash")
public Object[][] loginHash() {
    return new ExcelHelpers().getDataHashTable(
        ConfigData.EXCEL_DATA_FILE_PATH, "Login", 2, 3);
}

@Test(dataProvider = "loginHash")
public void testLogin(Hashtable<String, String> data) {
    loginPage.login(data.get("username"), data.get("password"));
}
```

---

## 📈 Báo cáo Allure

Sau khi chạy test:
```bash
# Chạy server tạm
allure serve target/allure-results

# Hoặc generate report tĩnh
allure generate target/allure-results --clean -o target/allure-report
```

Allure tự động đính kèm:
- ✅ Pass / ❌ Fail / ⛔ Skip
- Screenshot khi fail (và pass nếu bật)
- Video MP4 (nếu `RECORD_VIDEO=true`)
- Step trace từ các `@Step` trong Page/Keyword
- Thông tin môi trường

---

## 📝 Logging & Debug

- **Logger:** [LogUtils.java](src/main/java/com/automation/core/utils/LogUtils.java) (wrapper của Log4j2).
- **Cấu hình:** [log4j2.xml](src/main/resources/log4j2.xml).
- **Output:** console + `exports/logs/`.
- ⚠️ KHÔNG dùng `System.out.println` — dùng:
  ```java
  LogUtils.info("..."); LogUtils.error("..."); LogUtils.warn("...");
  ```

Để debug Appium → mở terminal riêng:
```bash
appium --log-level debug
```
Rồi đặt `APPIUM_DRIVER_LOCAL_SERVICE = false` để framework dùng Appium chạy thủ công.

---

## 🔧 Troubleshooting

| Triệu chứng | Nguyên nhân | Cách fix |
|---|---|---|
| `Could not start a new session` | Appium server chưa chạy / sai port | `adb devices`, đổi `port` trong suite, hoặc bật `APPIUM_DRIVER_LOCAL_SERVICE=true` |
| `No such element` ngay khi mở app | App chưa load xong | Tăng `TIMEOUT_EXPLICIT_DEFAULT` trong [config.properties](src/test/resources/configs/config.properties) |
| `'app' option is required` | APK không tồn tại theo path trong [device.json](src/test/resources/configs/device.json) | Bỏ APK vào `src/test/resources/apps/`, hoặc set `noReset=true` nếu app đã cài |
| Lombok không nhận `@Getter`/`@Slf4j` | Annotation Processor chưa bật | IntelliJ → Settings → Build → Compiler → Annotation Processors |
| `port already in use` khi chạy parallel | 2 thread dùng chung port | Mỗi `<test>` cần `port` + `systemPort` khác nhau |
| Allure report rỗng | Chạy `mvn` ở folder khác / xoá `aspectjweaver` | Chạy ở project root, không xoá `argLine` trong [pom.xml](pom.xml) |
| Test pass nhưng không có screenshot | `SCREENSHOT_FAIL/PASS=false` | Bật trong [config.properties](src/test/resources/configs/config.properties) |
| `adb devices` không thấy emulator | ADB server bị treo | `adb kill-server && adb start-server` |
