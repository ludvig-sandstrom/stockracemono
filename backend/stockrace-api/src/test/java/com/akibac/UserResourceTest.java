package com.akibac;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import model.User;

import static org.hamcrest.Matchers.*;

@QuarkusTest
public class UserResourceTest {

    // Hjälpmetod för att skapa en användare och returnera det skapade User-objektet
    // Detta är användbart för att förbereda testdata för andra tester
    private User createUser(String firstName, String lastName, String email) {
        User newUser = new User();
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        newUser.setEmail(email);

        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(newUser)
                .when()
                .post("/api/stockrace/users")
                .then()
                .statusCode(201) // Förväntar sig HTTP 201 Created
                .body("id", notNullValue()) // Kontrollerar att ett ID har genererats
                .extract().as(User.class); // Extraherar svaret som ett User-objekt
    }

    private ObjectNode getUserObject(long id, User user) {
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode jsonNode = objectMapper.createObjectNode();
        jsonNode.put("id", id);
        jsonNode.put("firstName", user.getFirstName());
        jsonNode.put("lastName", user.getLastName());
        jsonNode.put("email", user.getEmail());

        return jsonNode;
    }

    @Test
    void testCreateUserEndpoint() {
        // Testar att skapa en användare och verifierar svaret
        User createdUser = createUser("Ada", "Lovelace", "ada.lovelace@example.com");

        int actualIdFromResponse = RestAssured.given()
                .when()
                .get("/api/stockrace/users/" + createdUser.getId())
                .then()
                .statusCode(200)
                .extract().path("id");
        Assertions.assertEquals((int)createdUser.getId(), actualIdFromResponse, "User ID from response does not match expected ID.");

        RestAssured.given()
                .when()
                .get("/api/stockrace/users/" + createdUser.getId())
                .then()
                .statusCode(200)
                .body("firstName", is("Ada"))
                .body("lastName", is("Lovelace"))
                .body("email", is("ada.lovelace@example.com"));
    }

    @Test
    void testGetAllUsersEndpoint() {
        // Skapa några testanvändare för att säkerställa att listan inte är tom
        createUser("Grace", "Hopper", "grace.hopper@example.com");
        createUser("Alan", "Turing", "alan.turing@example.com");

        // Hämta alla användare och verifiera att vi får minst 2 (plus eventuella från andra tester)
        RestAssured.given()
                .when()
                .get("/api/stockrace/users")
                .then()
                .statusCode(200)
                .body("", Matchers.hasSize(Matchers.greaterThanOrEqualTo(2))) // Kontrollerar att listan innehåller minst 2 användare
                .body("email", Matchers.hasItems("grace.hopper@example.com", "alan.turing@example.com"));
    }

    @Test
    void testGetUserByIdEndpoint() {
        // Skapa en specifik användare att hämta
        User user = createUser("Marie", "Curie", "marie.curie@example.com");

        // Hämta användaren med dess ID och verifiera datan
        RestAssured.given()
                .when()
                .get("/api/stockrace/users/" + user.getId())
                .then()
                .statusCode(200)
                .body("firstName", is("Marie"))
                .body("lastName", is("Curie"))
                .body("email", is("marie.curie@example.com"));
    }

    @Test
    void testUpdateUserEndpoint() {
        User userToUpdate = createUser("Charles", "Babbage", "charles.babbage@example.com");
        userToUpdate.setFirstName("Charles Updated");
        userToUpdate.setEmail("charles.updated@example.com");

        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(getUserObject(userToUpdate.getId(), userToUpdate))
                .when()
                .put("/api/stockrace/users/" + userToUpdate.getId())
                .then()
                .statusCode(200) // Förväntar sig HTTP 200 OK för uppdatering
                .body("firstName", is("Charles Updated"))
                .body("email", is("charles.updated@example.com"));

        // Verifiera att uppdateringen är persistent genom att hämta användaren igen
        RestAssured.given()
                .when()
                .get("/api/stockrace/users/" + userToUpdate.getId())
                .then()
                .statusCode(200)
                .body("firstName", is("Charles Updated"))
                .body("email", is("charles.updated@example.com"));
    }

    @Test
    void testSoftDeleteUserEndpoint() {
        // Skapa en användare att soft-radera
        User userToDelete = createUser("Nikola", "Tesla", "nikola.tesla@example.com");

        // Utför soft delete
        RestAssured.given()
                .when()
                .delete("/api/stockrace/users/" + userToDelete.getId())
                .then()
                .statusCode(204); // Förväntar sig HTTP 204 No Content för lyckad delete

        // Försök att hämta den soft-raderade användaren - den ska inte hittas
        RestAssured.given()
                .when()
                .get("/api/stockrace/users/" + userToDelete.getId())
                .then()
                .statusCode(404); // Förväntar sig HTTP 404 Not Found

        // Verifiera att den soft-raderade användaren inte dyker upp i listan över alla användare
        RestAssured.given()
                .when()
                .get("/api/stockrace/users")
                .then()
                .statusCode(200)
                .body("email", Matchers.not(Matchers.hasItem("nikola.tesla@example.com")));
    }

    @Test
    void testCannotRecreateWithSoftDeletedEmail() {
        // Testa scenariot där en användare soft-raderas och sedan en ny användare med samma e-post skapas
        // This shouldn't be possible since the email address already exists in the database
        User user1 = createUser("Old", "User", "reused.email@example.com");

        // Soft-radera användare 1
        RestAssured.given()
                .when()
                .delete("/api/stockrace/users/" + user1.getId())
                .then()
                .statusCode(204);

        // Försök att skapa en ny användare med samma e-post
        User user2 = new User();
        user2.setFirstName("New");
        user2.setLastName("User");
        user2.setEmail("reused.email@example.com");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(user2)
            .when()
                .post("/api/stockrace/users/")
                .then()
                .statusCode(409);
    }
}
