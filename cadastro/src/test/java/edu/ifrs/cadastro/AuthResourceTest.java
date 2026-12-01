package edu.ifrs.cadastro;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

//testes de login e das permissões por perfil
@QuarkusTest
class AuthResourceTest {

    @Test
    void deveGerarTokenComSenhaCorreta() {
        given().contentType(ContentType.JSON)
                .body("{\"login\":\"recepcao\",\"senha\":\"recepcao123\"}")
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("token", notNullValue());
    }

    @Test
    void deveRecusarSenhaErrada() {
        given().contentType(ContentType.JSON)
                .body("{\"login\":\"recepcao\",\"senha\":\"errada\"}")
                .when().post("/api/auth/login")
                .then().statusCode(401);
    }

    @Test
    void deveExigirTokenNosEndpoints() {
        given().when().get("/api/tutores").then().statusCode(401);
    }

    @Test
    void tokenGeradoNoLoginDeveFuncionar() {
        String token = given().contentType(ContentType.JSON)
                .body("{\"login\":\"admin\",\"senha\":\"admin123\"}")
                .when().post("/api/auth/login")
                .then().statusCode(200).extract().path("token");
        given().auth().oauth2(token) // header Authorization: Bearer <token>
                .when().get("/api/tutores")
                .then().statusCode(200);
    }

    @Test
    @TestSecurity(user = "maria", roles = "recepcao")
    void recepcaoNaoPodeInativarTutor() {
        given().when().patch("/api/tutores/1/inativar").then().statusCode(403);
    }
}
