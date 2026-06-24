package com.example.odyssey.models.response.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * A catalog product from {@code GET /products} / {@code GET /products/{id}}.
 *
 * <p>Conceptually the "purchasable item" of this sample domain — the analogue of
 * an SKU or plan in a real product catalog.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductResponse {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    @JsonProperty("category")
    private String category;

    @JsonProperty("price")
    private Double price;

    @JsonProperty("discountPercentage")
    private Double discountPercentage;

    @JsonProperty("rating")
    private Double rating;

    @JsonProperty("stock")
    private Integer stock;

    @JsonProperty("brand")
    private String brand;

    @JsonProperty("thumbnail")
    private String thumbnail;
}
