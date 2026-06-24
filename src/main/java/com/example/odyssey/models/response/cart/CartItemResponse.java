package com.example.odyssey.models.response.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * A single product line inside a cart, with server-computed totals.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartItemResponse {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("price")
    private Double price;

    @JsonProperty("quantity")
    private Integer quantity;

    @JsonProperty("total")
    private Double total;

    @JsonProperty("discountPercentage")
    private Double discountPercentage;

    /** Per-line discounted price (present on the create/add response). */
    @JsonProperty("discountedPrice")
    private Double discountedPrice;

    /** Per-line discounted total (present on some update responses). */
    @JsonProperty("discountedTotal")
    private Double discountedTotal;

    @JsonProperty("thumbnail")
    private String thumbnail;
}
