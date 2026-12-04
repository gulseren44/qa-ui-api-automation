package base;

import com.microsoft.playwright.*;
import config.ConfigReader;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class BaseTest {

    protected static Playwright playwright;
    protected static Browser browser;
    protected BrowserContext context;
    protected Page page;

    protected static final String BASE_URL = ConfigReader.get("BASE_URL");
    protected static final String TEST_EMAIL = ConfigReader.get("TEST_EMAIL");
    protected static final String TEST_PASSWORD = ConfigReader.get("TEST_PASSWORD");

    @RegisterExtension
    TestWatcher hataKanitiDinleyicisi = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext extensionContext, Throwable cause) {
            if (page != null) {
                try {
                    Path klasor = Paths.get("target", "screenshots");
                    Files.createDirectories(klasor);

                    String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                    String testAdi = extensionContext.getRequiredTestMethod().getName();
                    Path dosyaYolu = klasor.resolve(testAdi + "_" + zaman + ".png");

                    page.screenshot(new Page.ScreenshotOptions()
                            .setPath(dosyaYolu)
                            .setFullPage(true));
                    Allure.addAttachment(
                            "Hata Ekran Görüntüsü - " + testAdi,
                            "image/png",
                            new ByteArrayInputStream(Files.readAllBytes(dosyaYolu)),
                            ".png"
                    );

                    System.out.println("Hata ekran görüntüsü kaydedildi: " + dosyaYolu.toAbsolutePath());
                } catch (Exception e) {
                    System.err.println("Ekran görüntüsü alınamadı: " + e.getMessage());
                }
            }
            baglamiKapat();
        }

        @Override
        public void testSuccessful(ExtensionContext extensionContext) {
            baglamiKapat();
        }

        @Override
        public void testAborted(ExtensionContext extensionContext, Throwable cause) {
            baglamiKapat();
        }

        @Override
        public void testDisabled(ExtensionContext extensionContext, Optional<String> reason) {
            baglamiKapat();
        }
    };

    @BeforeAll
    static void tarayiciyiBaslat() {
        playwright = Playwright.create();
        boolean headlessMod = Boolean.parseBoolean(System.getenv().getOrDefault("CI", "false"));
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(headlessMod)
        );
    }
    @BeforeEach
    void yeniSayfaAc() {
        context = browser.newContext();
        page = context.newPage();
    }

    private void baglamiKapat() {
        if (context != null) {
            context.close();
            context = null;
        }
    }

    @AfterAll
    static void tarayiciyiKapat() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}