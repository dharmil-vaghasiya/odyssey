package com.example.odyssey.models.request.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * One line item in a cart create/update request: a product id and a quantity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CartItemRequest {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("quantity")
    private Integer quantity;
}
