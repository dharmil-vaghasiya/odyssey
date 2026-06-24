package com.example.odyssey.steps;

import com.example.odyssey.clients.ProductClient;
import com.example.odyssey.context.JourneyContext;
import com.example.odyssey.enums.SortOrder;
import com.example.odyssey.models.response.product.ProductListResponse;
import com.example.odyssey.models.response.product.ProductResponse;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Journey step definitions for the Product (catalog) domain.
 */
public class ProductSteps {

    private final ProductClient productClient;

    public ProductSteps(ProductClient productClient) {
        this.productClient = productClient;
    }

    /** Browses the catalog: lists {@code limit} products sorted by price ascending. */
    @Step("ProductSteps: browse catalog (limit={limit})")
    public ProductListResponse browseCatalog(JourneyContext ctx, int limit) {
        Response response = productClient.listProducts(limit, "price", SortOrder.ASC, ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 200, "Browse product catalog");

        ProductListResponse catalog = response.as(ProductListResponse.class);
        assertThat(catalog.getProducts())
                .as("catalog should return at most the requested limit")
                .isNotEmpty()
                .hasSizeLessThanOrEqualTo(limit);
        return catalog;
    }

    @Step("ProductSteps: assert catalog sorted by price ascending")
    public void assertSortedByPriceAsc(ProductListResponse catalog) {
        var prices = catalog.getProducts().stream()
                .map(ProductResponse::getPrice)
                .toList();
        assertThat(prices)
                .as("product prices should be in ascending order")
                .isSorted();
    }
}
