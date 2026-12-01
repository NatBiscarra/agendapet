package edu.ifrs.cadastro;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

//testes dos endpoints de tutores (usa os dados do import.sql)
@QuarkusTest
//simula um usuário logado com esses perfis em todos os testes da classe
@TestSecurity(user = "teste", roles = { "admin", "recepcao" })
class TutorResourceTest {

    @Test
    void deveCriarTutor() {
        given().contentType(ContentType.JSON)
                .body("{\"nome\":\"Teste\",\"email\":\"teste-criar@email.com\"}")
                .when().post("/api/tutores")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("ativo", equalTo(true));
    }

    @Test
    void deveRecusarEmailInvalido() {
        given().contentType(ContentType.JSON)
                .body("{\"nome\":\"Teste\",\"email\":\"nao-e-email\"}")
                .when().post("/api/tutores")
                .then().statusCode(400);
    }

    @Test
    void deveRecusarEmailDuplicado() {
        given().contentType(ContentType.JSON)
                .body("{\"nome\":\"Outra Ana\",\"email\":\"ana@email.com\"}")
                .when().post("/api/tutores")
                .then().statusCode(409);
    }

    @Test
    void deveRetornar404ParaTutorInexistente() {
        given().when().get("/api/tutores/9999")
                .then().statusCode(404)
                .body("mensagem", equalTo("Tutor 9999 não encontrado"));
    }

    @Test
    void deveFiltrarPorNome() {
        given().queryParam("nome", "souza")
                .when().get("/api/tutores")
                .then().statusCode(200)
                .body("email", hasItem("ana@email.com"));
    }
}
