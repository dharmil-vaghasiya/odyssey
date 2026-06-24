package com.example.odyssey.models.response.cart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Paginated envelope returned by {@code GET /carts/user/{userId}} — all carts
 * owned by a single user.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserCartsResponse {

    @JsonProperty("carts")
    private List<CartResponse> carts;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("skip")
    private Integer skip;

    @JsonProperty("limit")
    private Integer limit;
}
