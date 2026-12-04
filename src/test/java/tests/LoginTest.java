package tests;

import base.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.AgendaPage;
import pages.LoginPage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Tag("ui")
    void gecerliBilgilerleGirisTesti() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.sayfayiAc(BASE_URL);
        // Kendi test hesabının e-posta ve şifresini buraya yaz:
        loginPage.girisYap(TEST_EMAIL, TEST_PASSWORD);

        // Giriş başarılıysa ajandadaki "Yapılacaklar" başlığının ekrana gelmesini bekle
        page.getByText("Yapılacaklar").waitFor();
        assertTrue(page.getByText("Yapılacaklar").isVisible());
    }

    @Test
    @DisplayName("TC-02: Hatalı şifre ile giriş engellenmeli ve uyarı görünmeli")
    @Tag("regression")
    @Tag("ui")
    void hataliSifreIleGirisTesti() {
        LoginPage loginPage = new LoginPage(page);

        loginPage.sayfayiAc(BASE_URL);
        loginPage.girisYap(TEST_EMAIL, "YanlisSifre123!");

        // Adım 1'de ekranda gördüğün gerçek hata mesajını (veya bir parçasını) tırnak içine yaz:
        assertTrue(
                loginPage.hataMesajiGorunuyorMu("E-posta veya şifre hatalı."),
                "Hatalı şifre uyarısı ekranda görünmedi!"
        );

        // Ajandaya girilemediğini de doğrula
        assertFalse(
                page.getByText("Yapılacaklar").isVisible(),
                "Hatalı şifreyle ajanda ekranına geçilmemeliydi!"
        );
    }

    @Test
    @DisplayName("TC-10: Çıkış yapıldığında oturum sonlanmalı ve giriş ekranına dönülmeli")
    @Tag("regression")
    @Tag("ui")
    void basariliCikisYapmaTesti() {
        LoginPage loginPage = new LoginPage(page);
        AgendaPage agendaPage = new AgendaPage(page);

        // 1. Önce geçerli bilgilerle giriş yap
        loginPage.sayfayiAc(BASE_URL);
        loginPage.girisYap(TEST_EMAIL, TEST_PASSWORD);
        agendaPage.sayfaninYuklenmesiniBekle();

        // 2. Üst bardaki çıkış butonuna tıkla
        agendaPage.cikisYap();

        // 3. Giriş ekranına dönüldüğünü ve ajandanın kapandığını doğrula
        assertTrue(
                loginPage.girisEkraniGorunuyorMu(),
                "Çıkış yapıldıktan sonra giriş ekranı görünmedi!"
        );
        assertFalse(
                page.getByText("Yapılacaklar").isVisible(),
                "Çıkış yapıldıktan sonra ajanda ekranı hâlâ görünür olmamalı!"
        );

        // 4. Sayfayı yenile ve oturumun gerçekten temizlendiğini doğrula
        page.reload();
        assertTrue(
                loginPage.girisEkraniGorunuyorMu(),
                "Sayfa yenilendiğinde oturum tekrar açıldı, çıkış kalıcı olmadı!"
        );
    }
}