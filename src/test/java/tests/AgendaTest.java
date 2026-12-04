package tests;

import base.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.AgendaPage;
import pages.LoginPage;

import static org.junit.jupiter.api.Assertions.*;

public class AgendaTest extends BaseTest {

    private AgendaPage agendaPage;

    @BeforeEach
    void ajandayaGirisYap() {
        LoginPage loginPage = new LoginPage(page);
        loginPage.sayfayiAc(BASE_URL);

        // Giriş yap VE mevcut gün verisini çeken GET isteğinin bitmesini bekle
        page.waitForResponse(
                response -> response.url().contains("agenda_days")
                        && response.request().method().equals("GET")
                        && response.ok(),
                () -> loginPage.girisYap(TEST_EMAIL, TEST_PASSWORD)
        );

        agendaPage = new AgendaPage(page);
        agendaPage.sayfaninYuklenmesiniBekle();
    }

    @Test
    @DisplayName("TC-04: Yeni görev eklendiğinde listede görünmeli ve sayfa yenilenince korunmalı")
    @Tag("smoke")
    @Tag("ui")
    void yeniGorevEklemeVeKalicilikTesti() {
        String benzersizGorev = "Otomasyon Görevi " + System.currentTimeMillis();

        // Görevi ekle VE gerçek kaydetme (POST) isteğinin tamamlanmasını bekle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevEkle(benzersizGorev)
        );

        // 1. Kontrol: Görev listede görünüyor mu?
        assertTrue(
                agendaPage.gorevListedeGorunuyorMu(benzersizGorev),
                "Eklenen görev listede görünmedi!"
        );

        // 2. Kontrol: Sayfayı yenile VE verilerin tekrar yüklenmesini (GET) bekle
        page.waitForResponse(
                response -> response.url().contains("agenda_days")
                        && response.request().method().equals("GET")
                        && response.ok(),
                () -> page.reload()
        );
        agendaPage.sayfaninYuklenmesiniBekle();

        assertTrue(
                agendaPage.gorevListedeGorunuyorMu(benzersizGorev),
                "Sayfa yenilendikten sonra eklenen görev kayboldu!"
        );

        // Teardown: Testin oluşturduğu deneme görevini temizle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevSil(benzersizGorev)
        );
    }

    @Test
    @DisplayName("TC-07: Boş veya sadece boşluk içeren görev eklenmemeli")
    @Tag("regression")
    @Tag("ui")
    void bosGorevEklenememeliTesti() {
        int baslangicSayisi = agendaPage.gorevSayisiniGetir();

        // 1. Hiçbir şey yazmadan "+" butonuna bas
        agendaPage.gorevEkle("");
        assertEquals(
                baslangicSayisi,
                agendaPage.gorevSayisiniGetir(),
                "Boş metin ile listeye yeni görev eklendi!"
        );

        // 2. Sadece boşluk karakterleri yazıp "+" butonuna bas
        agendaPage.gorevEkle("     ");
        assertEquals(
                baslangicSayisi,
                agendaPage.gorevSayisiniGetir(),
                "Sadece boşluk içeren metin ile listeye yeni görev eklendi!"
        );
    }

    @Test
    @DisplayName("TC-05: Görev tamamlandı işaretlenebilmeli ve içilen su sayacı güncellenmeli")
    @Tag("regression")
    @Tag("ui")
    void gorevTamamlamaVeSuSayaciTesti() {
        // 1. Önce test için temiz bir görev ekle ve kaydı bekle
        String gorev = "Tamamlanacak Görev " + System.currentTimeMillis();
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevEkle(gorev)
        );
        assertFalse(agendaPage.gorevTamamlandiMi(gorev), "Yeni eklenen görev başlangıçta tamamlanmış görünmemeli!");

        // 2. Görevi tamamlandı olarak işaretle ve kaydı bekle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.goreviTamamla(gorev)
        );
        assertTrue(agendaPage.gorevTamamlandiMi(gorev), "Görev işaretlendiği halde üstü çizilmedi!");

        // 3. İçilen su sayacını güncelle (zaten 1 ise 2. bardağa, değilse 1. bardağa tıkla)
        String oncekiSuSayaci = agendaPage.suSayaciniGetir();
        int hedefBardakIndex = oncekiSuSayaci.startsWith("1") ? 1 : 0;

        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.suBardaginaTikla(hedefBardakIndex)
        );
        String yeniSuSayaci = agendaPage.suSayaciniGetir();
        assertNotEquals(oncekiSuSayaci, yeniSuSayaci, "Su bardağına tıklandığı halde sayaç değişmedi!");

        // 4. Sayfayı yenile ve her iki değişikliğin korunduğunu doğrula
        page.waitForResponse(
                response -> response.url().contains("agenda_days")
                        && response.request().method().equals("GET")
                        && response.ok(),
                () -> page.reload()
        );
        agendaPage.sayfaninYuklenmesiniBekle();

        assertTrue(agendaPage.gorevTamamlandiMi(gorev), "Sayfa yenilenince görevin tamamlanma durumu kayboldu!");
        assertEquals(yeniSuSayaci, agendaPage.suSayaciniGetir(), "Sayfa yenilenince su sayacı korunmadı!");

        // Teardown: Testin oluşturduğu deneme görevini temizle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevSil(gorev)
        );
    }

}