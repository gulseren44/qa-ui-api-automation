package tests;

import config.ConfigReader;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Tag("api")
@Tag("smoke")
public class AuthApiTest {

    private static final String API_KEY = ConfigReader.get("API_KEY");
    private static final String TEST_EMAIL = ConfigReader.get("TEST_EMAIL");
    private static final String TEST_PASSWORD = ConfigReader.get("TEST_PASSWORD");

    @BeforeAll
    static void apiAyarlariniYukle() {
        RestAssured.baseURI = ConfigReader.get("API_BASE_URL");
    }

    @Test
    @DisplayName("TC-01 (API): Geçerli bilgilerle 200 dönmeli ve access_token üretilmeli")
    void gecerliBilgilerleTokenAlinabilmeli() {
        String istekGovdesi = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(TEST_EMAIL, TEST_PASSWORD);

        given()
                .header("apikey", API_KEY)
                .contentType(ContentType.JSON)
                .queryParam("grant_type", "password")
                .body(istekGovdesi)
                .when()
                .post("/auth/v1/token")
                .then()
                .statusCode(200)
                .body("access_token", not(emptyOrNullString()))
                .body("token_type", equalTo("bearer"))
                .body("user.email", equalTo(TEST_EMAIL));
    }

    @Test
    @DisplayName("TC-02 (API): Hatalı şifreyle 400 dönmeli ve token verilmemeli")
    void hataliSifreyleTokenAlinamamali() {
        String istekGovdesi = """
                {
                  "email": "%s",
                  "password": "YanlisSifre123!"
                }
                """.formatted(TEST_EMAIL);

        given()
                .header("apikey", API_KEY)
                .contentType(ContentType.JSON)
                .queryParam("grant_type", "password")
                .body(istekGovdesi)
                .when()
                .post("/auth/v1/token")
                .then()
                .statusCode(400)
                .body("access_token", nullValue());
    }
}