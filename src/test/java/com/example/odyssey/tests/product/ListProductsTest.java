package com.example.odyssey.tests.product;

import com.example.odyssey.base.BaseTest;
import com.example.odyssey.enums.SortOrder;
import com.example.odyssey.models.response.product.ProductListResponse;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Single-endpoint tests for {@code GET /products}.
 *
 * <p>Covers the pagination envelope and the {@code sortBy}/{@code order} query
 * parameters — the kind of list-endpoint behavior worth pinning down once and
 * reusing everywhere.
 */
@Feature("Products")
public class ListProductsTest extends BaseTest {

    @Test(groups = {"regression", "products", "smoke"})
    @Story("GET /products honors the limit and returns the pagination envelope")
    public void listProducts_withLimit_respectsPagination() {
        int limit = 5;
        Response response = productClient.listProducts(limit, "title", SortOrder.ASC, token());
        ResponseAssertions.assertStatus(response, 200, "GET /products");

        // Contract check — the pagination envelope must satisfy the published schema.
        response.then().assertThat()
                .body(matchesJsonSchemaInClasspath("schemas/product/product-list-schema.json"));

        ProductListResponse page = response.as(ProductListResponse.class);
        assertThat(page.getProducts()).as("page size").hasSize(limit);
        assertThat(page.getLimit()).as("echoed limit").isEqualTo(limit);
        assertThat(page.getTotal()).as("total catalog size").isGreaterThan(limit);
    }

    @Test(groups = {"regression", "products"})
    @Story("GET /products?sortBy=price&order=asc returns prices in ascending order")
    public void listProducts_sortedByPriceAsc_isOrdered() {
        Response response = productClient.listProducts(20, "price", SortOrder.ASC, token());
        ResponseAssertions.assertStatus(response, 200, "GET /products sorted");

        ProductListResponse page = response.as(ProductListResponse.class);
        var prices = page.getProducts().stream()
                .map(p -> p.getPrice())
                .toList();
        assertThat(prices).as("prices ascending").isSorted();
    }
}
