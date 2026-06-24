package com.example.odyssey.clients;

import com.example.odyssey.models.request.cart.CreateCartRequest;
import com.example.odyssey.models.request.cart.UpdateCartRequest;
import com.example.odyssey.utils.ApiPaths;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * Cart endpoints: create, fetch-by-id, fetch-by-user, update, delete.
 */
public class CartClient extends BaseApiClient {

    @Step("POST /carts/add — create cart")
    public Response createCart(CreateCartRequest request, String token) {
        return authed(token)
                .body(request)
                .when()
                .post(ApiPaths.CARTS_ADD)
                .then()
                .extract().response();
    }

    @Step("GET /carts/{cartId} — get cart by id")
    public Response getCartById(int cartId, String token) {
        return authed(token)
                .pathParam("cartId", cartId)
                .when()
                .get(ApiPaths.CART_BY_ID)
                .then()
                .extract().response();
    }

    @Step("GET /carts/user/{userId} — get carts for user")
    public Response getCartsByUser(int userId, String token) {
        return authed(token)
                .pathParam("userId", userId)
                .when()
                .get(ApiPaths.CART_BY_USER)
                .then()
                .extract().response();
    }

    @Step("PUT /carts/{cartId} — update cart items")
    public Response updateCart(int cartId, UpdateCartRequest request, String token) {
        return authed(token)
                .pathParam("cartId", cartId)
                .body(request)
                .when()
                .put(ApiPaths.CART_BY_ID)
                .then()
                .extract().response();
    }

    @Step("DELETE /carts/{cartId} — delete cart")
    public Response deleteCart(int cartId, String token) {
        return authed(token)
                .pathParam("cartId", cartId)
                .when()
                .delete(ApiPaths.CART_BY_ID)
                .then()
                .extract().response();
    }
}
