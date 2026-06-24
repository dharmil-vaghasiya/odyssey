package com.example.odyssey.steps;

import com.example.odyssey.clients.CartClient;
import com.example.odyssey.context.JourneyContext;
import com.example.odyssey.models.request.cart.CartItemRequest;
import com.example.odyssey.models.request.cart.CreateCartRequest;
import com.example.odyssey.models.request.cart.UpdateCartRequest;
import com.example.odyssey.models.response.cart.CartResponse;
import com.example.odyssey.models.response.cart.UserCartsResponse;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Journey step definitions for the Cart domain.
 *
 * <p>A cart is the sample's "owned aggregate": it belongs to a user and holds a list
 * of product line items with server-computed totals. These steps create a cart,
 * read a user's existing cart, and update its contents — asserting the recomputed
 * totals each time.
 */
public class CartSteps {

    private final CartClient cartClient;

    public CartSteps(CartClient cartClient) {
        this.cartClient = cartClient;
    }

    /**
     * Creates a cart for the authenticated user from the given line items.
     * Returns the created cart (with server-computed totals) for assertion.
     */
    @Step("CartSteps: create cart for current user")
    public CartResponse createCart(JourneyContext ctx, List<CartItemRequest> items) {
        CreateCartRequest request = CreateCartRequest.builder()
                .userId(ctx.getUserId())
                .products(items)
                .build();

        Response response = cartClient.createCart(request, ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 201, "Create cart");

        CartResponse cart = response.as(CartResponse.class);
        assertThat(cart.getId()).as("created cart id").isNotNull();
        ctx.setCartId(cart.getId());
        return cart;
    }

    /**
     * Fetches the authenticated user's existing cart and records its id in the
     * context, so a later step can update it. (Each seeded user owns one cart.)
     */
    @Step("CartSteps: load current user's existing cart")
    public CartResponse loadMyCart(JourneyContext ctx) {
        Response response = cartClient.getCartsByUser(ctx.getUserId(), ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 200, "Get carts for current user");

        UserCartsResponse carts = response.as(UserCartsResponse.class);
        assertThat(carts.getCarts())
                .as("seeded user should own at least one cart")
                .isNotEmpty();

        CartResponse cart = carts.getCarts().get(0);
        ctx.setCartId(cart.getId());
        return cart;
    }

    /**
     * Replaces the contents of the context's current cart with the given items
     * ({@code merge=false}), so the recomputed totals reflect exactly these items.
     */
    @Step("CartSteps: replace cart items")
    public CartResponse replaceCartItems(JourneyContext ctx, List<CartItemRequest> items) {
        UpdateCartRequest request = UpdateCartRequest.builder()
                .merge(false)
                .products(items)
                .build();

        Response response = cartClient.updateCart(ctx.getCartId(), request, ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 200, "Update cart items");
        return response.as(CartResponse.class);
    }

    // ── Assertions ───────────────────────────────────────────────────────────

    /**
     * Asserts the cart belongs to the expected user and its roll-up totals match the
     * requested items: {@code totalProducts} = number of distinct lines and
     * {@code totalQuantity} = sum of quantities.
     */
    @Step("CartSteps: assert cart matches requested items")
    public void assertCartMatches(CartResponse cart, List<CartItemRequest> expectedItems, int expectedUserId) {
        int expectedQuantity = expectedItems.stream()
                .mapToInt(CartItemRequest::getQuantity)
                .sum();

        assertThat(cart.getUserId()).as("cart owner").isEqualTo(expectedUserId);
        assertThat(cart.getProducts()).as("cart line items").hasSize(expectedItems.size());
        assertThat(cart.getTotalProducts()).as("totalProducts").isEqualTo(expectedItems.size());
        assertThat(cart.getTotalQuantity()).as("totalQuantity").isEqualTo(expectedQuantity);
        assertThat(cart.getTotal()).as("cart total").isPositive();
    }

    /** Asserts the cart's quantity roll-up equals the sum of the requested items. */
    @Step("CartSteps: assert total quantity")
    public void assertTotalQuantity(CartResponse cart, List<CartItemRequest> expectedItems) {
        int expectedQuantity = expectedItems.stream()
                .mapToInt(CartItemRequest::getQuantity)
                .sum();
        assertThat(cart.getTotalQuantity()).as("totalQuantity").isEqualTo(expectedQuantity);
    }
}
