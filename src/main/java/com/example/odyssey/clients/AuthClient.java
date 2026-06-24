package com.example.odyssey.clients;

import com.example.odyssey.models.request.auth.LoginRequest;
import com.example.odyssey.utils.ApiPaths;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * Auth endpoints. Like every client, this class only makes HTTP calls — it never
 * asserts or stores state. Assertions live in {@code AuthManager} / the Steps layer.
 */
public class AuthClient extends BaseApiClient {

    @Step("POST /auth/login — authenticate")
    public Response login(LoginRequest request) {
        return given()
                .body(request)
                .when()
                .post(ApiPaths.AUTH_LOGIN)
                .then()
                .extract().response();
    }

    @Step("GET /auth/me — current user")
    public Response me(String token) {
        return authed(token)
                .when()
                .get(ApiPaths.AUTH_ME)
                .then()
                .extract().response();
    }
}
