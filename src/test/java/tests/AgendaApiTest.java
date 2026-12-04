package tests;

import config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@Tag("api")
@Tag("smoke")
public class AgendaApiTest {

    private static final String API_KEY = ConfigReader.get("API_KEY");
    private static final String TEST_EMAIL = ConfigReader.get("TEST_EMAIL");
    private static final String TEST_PASSWORD = ConfigReader.get("TEST_PASSWORD");
    private static String accessToken;

    @BeforeAll
    static void tokenAlVeAyarla() {
        RestAssured.baseURI = ConfigReader.get("API_BASE_URL");

        String girisGovdesi = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(TEST_EMAIL, TEST_PASSWORD);

        // Diğer testlerde kullanmak üzere geçerli access_token'ı dinamik olarak çekiyoruz
        accessToken = given()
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
    @DisplayName("TC-03 (API): Geçerli token ile seçili günün ajanda verisi 200 dönmeli")
    void gecerliTokenIleGunlukVeriGetirilebilmeli() {
        String bugun = LocalDate.now().toString(); // Örn: 2026-12-02

        given()
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + accessToken)
                .queryParam("select", "content")
                .queryParam("entry_date", "eq." + bugun)
                .when()
                .get("/rest/v1/agenda_days")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", isA(List.class));
    }

    @Test
    @DisplayName("API-04: Geçersiz token ile ajanda verisine erişim reddedilmeli (401)")
    void gecersizTokenIleVeriErisimiReddedilmeli() {
        try {
            int statusCode = given()
                    .header("apikey", API_KEY)
                    .header("Authorization", "Bearer gecersiz.sahte.token")
                    .queryParam("select", "*")
                    .when()
                    .get("/rest/v1/agenda_days")
                    .then()
                    .extract()
                    .statusCode();

            assertEquals(401, statusCode, "Geçersiz token ile 401 dönmeliydi!");
        } catch (Exception e) {
            if (e instanceof io.restassured.internal.http.HttpResponseException httpEx) {
                assertEquals(401, httpEx.getStatusCode(), "Geçersiz token ile 401 dönmeliydi!");
            } else {
                fail("Beklenmeyen bir hata oluştu: " + e.getMessage());
            }
        }
    }
}