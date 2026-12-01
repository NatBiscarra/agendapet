package edu.ifrs.cadastro;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

//testes dos endpoints de pets (usa os dados do import.sql)
@QuarkusTest
//simula um usuario logado com esses perfis em todos os testes da classe
@TestSecurity(user = "teste", roles = { "admin", "recepcao" })
class PetResourceTest {

    @Test
    void deveConsultarPetComTutor() {
        given().when().get("/api/pets/3")
                .then().statusCode(200)
                .body("nome", equalTo("Thor"))
                .body("tutor.id", equalTo(2));
    }

    @Test
    void deveCriarPetParaTutor() {
        given().contentType(ContentType.JSON)
                .body("{\"nome\":\"Luna\",\"especie\":\"Gato\",\"dataNascimento\":\"2023-01-01\"}")
                .when().post("/api/tutores/2/pets")
                .then().statusCode(201)
                .body("tutor.id", equalTo(2))
                .body("ativo", equalTo(true));
    }

    @Test
    void naoDeveCriarPetParaTutorInativo() {
        given().contentType(ContentType.JSON)
                .body("{\"nome\":\"X\",\"especie\":\"Gato\"}")
                .when().post("/api/tutores/3/pets")
                .then().statusCode(422);
    }

    @Test
    void deveInativarPet() {
        given().when().patch("/api/pets/5/inativar")
                .then().statusCode(200)
                .body("ativo", equalTo(false));
    }
}
