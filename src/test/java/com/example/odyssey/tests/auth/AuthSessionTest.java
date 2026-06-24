package com.example.odyssey.tests.auth;

import com.example.odyssey.base.BaseTest;
import com.example.odyssey.clients.AuthClient;
import com.example.odyssey.models.request.auth.LoginRequest;
import com.example.odyssey.models.response.user.UserResponse;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Single-endpoint tests for the auth/session surface.
 *
 * <p>Shows the "unit" style of API testing: each test targets one endpoint and one
 * behavior — including the negative cases that journeys don't cover — using a client
 * directly rather than the Steps layer.
 */
@Feature("Auth")
public class AuthSessionTest extends BaseTest {

    private final AuthClient authClient = new AuthClient();

    @Test(groups = {"regression", "auth", "smoke"})
    @Story("GET /auth/me with a valid token returns the current user")
    public void me_withValidToken_returns200() {
        Response response = authClient.me(token());
        ResponseAssertions.assertStatus(response, 200, "GET /auth/me");

        UserResponse me = response.as(UserResponse.class);
        assertThat(me.getId()).as("user id").isPositive();
        assertThat(me.getUsername()).as("username").isNotBlank();
    }

    @Test(groups = {"regression", "auth"})
    @Story("GET /auth/me with an invalid token returns 401")
    public void me_withInvalidToken_returns401() {
        Response response = authClient.me("not-a-real-token");
        ResponseAssertions.assertStatus(response, 401, "GET /auth/me with invalid token");
    }

    @Test(groups = {"regression", "auth"})
    @Story("POST /auth/login with wrong credentials returns 400")
    public void login_withInvalidCredentials_returns400() {
        LoginRequest bad = LoginRequest.builder()
                .username("definitely-not-a-user")
                .password("wrong-password")
                .build();

        Response response = authClient.login(bad);
        ResponseAssertions.assertStatus(response, 400, "POST /auth/login with invalid credentials");
    }
}
