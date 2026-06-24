package com.example.odyssey.data;

import com.example.odyssey.models.request.cart.CartItemRequest;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Per-journey test-data generator.
 *
 * <p>One instance is created per {@link com.example.odyssey.context.JourneyContext}.
 * Its randomness is <b>seeded by the journey id</b>, so a given journey run always
 * produces the same selections (reproducible failures) while parallel journeys with
 * different ids never collide.
 *
 * <p>Obtain via {@code ctx.data()} — never construct directly.
 *
 * <pre>{@code
 * List<CartItemRequest> items = ctx.data().cartItems(3);
 * cartSteps.createCart(ctx, items);
 * }</pre>
 */
public final class JourneyDataBuilder {

    /** DummyJSON has 194 products; keep selections comfortably inside that range. */
    private static final int MAX_PRODUCT_ID = 150;
    private static final int MAX_QUANTITY = 5;

    private final Random random;

    private JourneyDataBuilder(String journeyId) {
        // Seed from the journey id so the same run reproduces the same data.
        this.random = new Random(journeyId.hashCode());
    }

    public static JourneyDataBuilder forJourney(String journeyId) {
        return new JourneyDataBuilder(journeyId);
    }

    /**
     * Builds {@code count} cart line items with <em>distinct</em> product ids and
     * random quantities. Distinct ids guarantee the cart's {@code totalProducts}
     * equals {@code count}, which the journeys assert against.
     */
    public List<CartItemRequest> cartItems(int count) {
        Set<Integer> ids = new LinkedHashSet<>();
        while (ids.size() < count) {
            ids.add(1 + random.nextInt(MAX_PRODUCT_ID));
        }

        List<CartItemRequest> items = new ArrayList<>(count);
        for (Integer id : ids) {
            items.add(CartItemRequest.builder()
                    .id(id)
                    .quantity(1 + random.nextInt(MAX_QUANTITY))
                    .build());
        }
        return items;
    }

    /** A single random product id in the valid range — handy for fetch-by-id steps. */
    public int randomProductId() {
        return 1 + random.nextInt(MAX_PRODUCT_ID);
    }
}
