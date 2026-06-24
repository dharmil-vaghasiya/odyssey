package com.example.odyssey.tests.user;

import com.example.odyssey.base.BaseTest;
import com.example.odyssey.models.response.user.UserResponse;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Single-endpoint tests for {@code GET /users/{id}}.
 *
 * <p>Demonstrates two complementary checks on one response: precise field
 * assertions (AssertJ) <em>and</em> a JSON-schema contract check
 * (REST Assured's schema validator against {@code schemas/user/...}).
 */
@Feature("Users")
public class GetUserByIdTest extends BaseTest {

    @Test(groups = {"regression", "users", "smoke"})
    @Story("GET /users/{id} returns the user and matches the response schema")
    public void getUserById_validId_returns200AndMatchesSchema() {
        Response response = userClient.getUserById(1, token());
        ResponseAssertions.assertStatus(response, 200, "GET /users/1");

        // Contract check — the whole payload must satisfy the published schema.
        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/user/user-response-schema.json"));

        // Field checks — the specific values this test cares about.
        UserResponse user = response.as(UserResponse.class);
        assertThat(user.getId()).as("user id").isEqualTo(1);
        assertThat(user.getUsername()).as("username").isNotBlank();
        assertThat(user.getEmail()).as("email").contains("@");
    }

    @Test(groups = {"regression", "users"})
    @Story("GET /users/{id} with an unknown id returns 404")
    public void getUserById_unknownId_returns404() {
        Response response = userClient.getUserById(999_999, token());
        ResponseAssertions.assertStatus(response, 404, "GET /users/999999");
    }
}
