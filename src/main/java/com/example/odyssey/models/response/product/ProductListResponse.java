package com.example.odyssey.models.response.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Paginated envelope returned by {@code GET /products} and {@code GET /products/search}.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductListResponse {

    @JsonProperty("products")
    private List<ProductResponse> products;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("skip")
    private Integer skip;

    @JsonProperty("limit")
    private Integer limit;
}
