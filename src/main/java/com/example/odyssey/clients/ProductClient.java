package com.example.odyssey.clients;

import com.example.odyssey.enums.SortOrder;
import com.example.odyssey.utils.ApiPaths;
import io.qameta.allure.Step;
import io.restassured.response.Response;

/**
 * Product (catalog) endpoints: list with sorting/pagination, fetch-by-id, search.
 */
public class ProductClient extends BaseApiClient {

    @Step("GET /products — list (limit={limit}, sortBy={sortBy} {order})")
    public Response listProducts(int limit, String sortBy, SortOrder order, String token) {
        return authed(token)
                .queryParam("limit", limit)
                .queryParam("sortBy", sortBy)
                .queryParam("order", order.wireValue())
                .when()
                .get(ApiPaths.PRODUCTS)
                .then()
                .extract().response();
    }

    @Step("GET /products/{productId} — get product by id")
    public Response getProductById(int productId, String token) {
        return authed(token)
                .pathParam("productId", productId)
                .when()
                .get(ApiPaths.PRODUCT_BY_ID)
                .then()
                .extract().response();
    }

    @Step("GET /products/search — search (q={query})")
    public Response searchProducts(String query, String token) {
        return authed(token)
                .queryParam("q", query)
                .when()
                .get(ApiPaths.PRODUCTS_SEARCH)
                .then()
                .extract().response();
    }
}
