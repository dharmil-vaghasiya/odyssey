package com.example.odyssey.models.response.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * A cart from {@code POST /carts/add}, {@code GET /carts/{id}}, {@code PUT /carts/{id}}.
 *
 * <p>This is the central "owned aggregate" of the sample domain: a cart belongs to
 * one {@code userId} and contains a list of {@link CartItemResponse} products, with
 * server-computed roll-up totals the journeys assert against.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartResponse {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("userId")
    private Integer userId;

    @JsonProperty("products")
    private List<CartItemResponse> products;

    @JsonProperty("total")
    private Double total;

    @JsonProperty("discountedTotal")
    private Double discountedTotal;

    @JsonProperty("totalProducts")
    private Integer totalProducts;

    @JsonProperty("totalQuantity")
    private Integer totalQuantity;
}
