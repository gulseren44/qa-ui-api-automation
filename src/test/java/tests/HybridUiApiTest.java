package tests;

import base.BaseTest;
import config.ConfigReader;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import pages.AgendaPage;
import pages.LoginPage;

import java.time.LocalDate;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@Tag("regression")
@Tag("ui")
public class HybridUiApiTest extends BaseTest {

    private static final String API_BASE_URL = ConfigReader.get("API_BASE_URL");
    private static final String API_KEY = ConfigReader.get("API_KEY");

    private String accessTokenAl() {
        String girisGovdesi = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(TEST_EMAIL, TEST_PASSWORD);

        return given()
                .baseUri(API_BASE_URL)
                .header("apikey", API_KEY)
                .contentType(ContentType.JSON)
                .queryParam("grant_type", "password")
                .body(girisGovdesi)
                .when()
                .post("/auth/v1/token")
                .then()
                .statusCode(200)
                .extract()
                .path("access_token");
    }

    @Test
    @DisplayName("UI-API Tutarlılık: Arayüzden eklenen görev API'de görünmeli, silinince API'den de kalkmalı")
    void uiIleEklenenGorevApiIleDogrulanmali() {
        String accessToken = accessTokenAl();
        String bugun = LocalDate.now().toString();
        String benzersizGorev = "Hibrit Test Görevi " + System.currentTimeMillis();

        // 1. UI üzerinden giriş yap ve gün verisinin yüklenmesini bekle
        LoginPage loginPage = new LoginPage(page);
        loginPage.sayfayiAc(BASE_URL);
        page.waitForResponse(
                response -> response.url().contains("agenda_days")
                        && response.request().method().equals("GET")
                        && response.ok(),
                () -> loginPage.girisYap(TEST_EMAIL, TEST_PASSWORD)
        );

        AgendaPage agendaPage = new AgendaPage(page);
        agendaPage.sayfaninYuklenmesiniBekle();

        // 2. UI üzerinden yeni görev ekle ve kaydı bekle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevEkle(benzersizGorev)
        );

        // 3. API üzerinden bugünün kaydını çek ve UI'dan eklenen görevin veritabanında olduğunu doğrula
        given()
                .baseUri(API_BASE_URL)
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + accessToken)
                .queryParam("select", "content")
                .queryParam("entry_date", "eq." + bugun)
                .when()
                .get("/rest/v1/agenda_days")
                .then()
                .statusCode(200)
                .body(containsString(benzersizGorev));

        // 4. Teardown: Görevi UI'dan sil ve kaydı bekle
        page.waitForResponse(
                response -> response.url().contains("on_conflict")
                        && response.request().method().equals("POST")
                        && response.ok(),
                () -> agendaPage.gorevSil(benzersizGorev)
        );

        // 5. API üzerinden görevin artık veritabanında olmadığını doğrula
        given()
                .baseUri(API_BASE_URL)
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + accessToken)
                .queryParam("select", "content")
                .queryParam("entry_date", "eq." + bugun)
                .when()
                .get("/rest/v1/agenda_days")
                .then()
                .statusCode(200)
                .body(not(containsString(benzersizGorev)));
    }
}