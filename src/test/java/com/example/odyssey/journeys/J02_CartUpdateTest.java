package com.example.odyssey.journeys;

import com.example.odyssey.base.BaseJourneyTest;
import com.example.odyssey.models.request.cart.CartItemRequest;
import com.example.odyssey.models.response.cart.CartResponse;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.List;

/**
 * J02 — Update an existing cart.
 *
 * <p>A signed-in user loads their existing cart, replaces its contents with a new
 * set of products, and the journey asserts the recomputed totals reflect the new
 * items. This exercises the read → mutate → re-read shape against a persisted
 * resource (each seeded user owns exactly one cart).
 */
@Epic("E2E Journeys")
@Feature("J02 - Cart Update")
public class J02_CartUpdateTest extends BaseJourneyTest {

    public J02_CartUpdateTest() {
        super("J02");
    }

    @Test(groups = {"journey"})
    public void user_replacesItemsInExistingCart() {

        // ── 1. Authenticate.
        userSteps.authenticate(ctx);

        // ── 2. Load the user's existing cart (records its id in the context).
        cartSteps.loadMyCart(ctx);

        // ── 3. Replace the cart contents with a fresh set of 2 products.
        List<CartItemRequest> newItems = ctx.data().cartItems(2);
        CartResponse updated = cartSteps.replaceCartItems(ctx, newItems);

        // ── 4. The recomputed cart should reflect exactly the new items.
        cartSteps.assertCartMatches(updated, newItems, ctx.getUserId());
        cartSteps.assertTotalQuantity(updated, newItems);
    }
}
