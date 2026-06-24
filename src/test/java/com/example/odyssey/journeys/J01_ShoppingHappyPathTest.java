package com.example.odyssey.journeys;

import com.example.odyssey.base.BaseJourneyTest;
import com.example.odyssey.models.request.cart.CartItemRequest;
import com.example.odyssey.models.response.auth.LoginResponse;
import com.example.odyssey.models.response.cart.CartResponse;
import com.example.odyssey.models.response.product.ProductListResponse;
import com.example.odyssey.models.response.user.UserResponse;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import java.util.List;

/**
 * J01 — Core happy path.
 *
 * <p>A signed-in user verifies their profile, browses the catalog, and creates a
 * cart from several products; the journey asserts the server-computed totals match
 * what was requested. This is the canonical "everything works" flow and doubles as
 * the smoke test.
 *
 * <p>Read top-to-bottom, this test is the spec for the feature: every line is a
 * business step, and the how (HTTP calls, JSON, headers) lives in the layers below.
 */
@Epic("E2E Journeys")
@Feature("J01 - Shopping Happy Path")
public class J01_ShoppingHappyPathTest extends BaseJourneyTest {

    public J01_ShoppingHappyPathTest() {
        super("J01");
    }

    @Test(groups = {"journey", "smoke"})
    public void user_authenticates_browsesCatalog_createsCart() {

        // ── 1. Authenticate: lease a pooled account and log in. The token and the
        //       user id are stored in the journey context for the steps that follow.
        LoginResponse auth = userSteps.authenticate(ctx);

        // ── 2. Verify the signed-in profile matches the authenticated identity.
        UserResponse profile = userSteps.getCurrentUser(ctx);
        userSteps.assertProfileMatchesAuth(profile, auth);

        // ── 3. Browse the catalog and confirm it comes back sorted as requested.
        ProductListResponse catalog = productSteps.browseCatalog(ctx, 10);
        productSteps.assertSortedByPriceAsc(catalog);

        // ── 4. Build a cart of 3 distinct products and create it.
        List<CartItemRequest> items = ctx.data().cartItems(3);
        CartResponse cart = cartSteps.createCart(ctx, items);

        // ── 5. The created cart should belong to this user and its roll-up totals
        //       should match exactly what we asked for.
        cartSteps.assertCartMatches(cart, items, ctx.getUserId());

        // Note: DummyJSON simulates writes, so the created cart isn't persisted and
        // there's nothing to delete in teardown — the journey only releases its
        // leased account. Against a real backend you would register the new cart id
        // (ctx.registerCreatedCart) so JourneyCleanup deletes it.
    }
}
