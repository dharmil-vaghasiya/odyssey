package com.example.odyssey.models.request.cart;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Singular;

import java.util.List;

/**
 * Payload for {@code POST /carts/add} — create a cart for a user with line items.
 *
 * <p>{@code @Singular} lets a journey add items one at a time fluently:
 * <pre>{@code
 * CreateCartRequest.builder()
 *     .userId(1)
 *     .product(CartItemRequest.builder().id(144).quantity(2).build())
 *     .product(CartItemRequest.builder().id(98).quantity(1).build())
 *     .build();
 * }</pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateCartRequest {

    @JsonProperty("userId")
    private Integer userId;

    @Singular("product")
    @JsonProperty("products")
    private List<CartItemRequest> products;
}
