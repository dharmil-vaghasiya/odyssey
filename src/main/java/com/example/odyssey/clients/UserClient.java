package com.example.odyssey.clients;

import com.example.odyssey.models.request.user.CreateUserRequest;
import com.example.odyssey.utils.ApiPaths;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * User endpoints: list, fetch-by-id, search, create.
 */
public class UserClient extends BaseApiClient {

    @Step("GET /users — list users (limit={limit}, skip={skip})")
    public Response listUsers(int limit, int skip, String token) {
        return authed(token)
                .queryParam("limit", limit)
                .queryParam("skip", skip)
                .when()
                .get(ApiPaths.USERS)
                .then()
                .extract().response();
    }

    @Step("GET /users/{userId} — get user by id")
    public Response getUserById(int userId, String token) {
        return authed(token)
                .pathParam("userId", userId)
                .when()
                .get(ApiPaths.USER_BY_ID)
                .then()
                .extract().response();
    }

    @Step("GET /users/search — search users (q={query})")
    public Response searchUsers(String query, String token) {
        return authed(token)
                .queryParam("q", query)
                .when()
                .get(ApiPaths.USERS_SEARCH)
                .then()
                .extract().response();
    }

    @Step("POST /users/add — create user")
    public Response createUser(CreateUserRequest request, String token) {
        return authed(token)
                .body(request)
                .when()
                .post(ApiPaths.USERS_ADD)
                .then()
                .extract().response();
    }
}
