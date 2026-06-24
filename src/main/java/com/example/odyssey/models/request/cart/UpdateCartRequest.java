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
 * Payload for {@code PUT /carts/{id}} — update a cart's line items.
 *
 * <p>{@code merge=true} adds to the existing items; {@code merge=false} replaces them.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateCartRequest {

    @JsonProperty("merge")
    private Boolean merge;

    @Singular("product")
    @JsonProperty("products")
    private List<CartItemRequest> products;
}
