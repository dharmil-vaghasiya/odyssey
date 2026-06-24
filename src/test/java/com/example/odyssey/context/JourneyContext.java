package com.example.odyssey.context;

import com.example.odyssey.data.JourneyDataBuilder;
import com.example.odyssey.registry.TestAccount;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Single state carrier for one end-to-end journey.
 *
 * <p><b>Design rules:</b>
 * <ul>
 *   <li>One {@code JourneyContext} per test method — never shared across tests.</li>
 *   <li>Request payloads are <em>not</em> stored here. Build them at the call site
 *       via {@link #data()} and pass them straight to step methods.</li>
 *   <li><b>Runtime fields</b> are written by step methods after API calls succeed;
 *       later steps and the test read them back to chain the flow.</li>
 *   <li>The {@code journeyId} is the tracing handle — it namespaces generated data
 *       and tags everything created during the run for cleanup.</li>
 * </ul>
 *
 * <h3>Multi-user journeys (e.g. sharing between two users)</h3>
 * Create a second context for the other actor and pass both into the relevant step
 * methods. Keep this class representing exactly one actor.
 */
public class JourneyContext {

    /** Unique id for this journey run. All generated data is namespaced by this value. */
    @Getter
    private final String journeyId;

    /** Journey-scoped, seeded data builder. */
    private final JourneyDataBuilder data;

    /**
     * @param journeyPrefix class-derived prefix, e.g. {@code "J01"} from
     *                      {@code J01_ShoppingHappyPathTest}. Combined with a short
     *                      UUID into a unique, traceable journey id.
     */
    public JourneyContext(String journeyPrefix) {
        this.journeyId = journeyPrefix + "-" + UUID.randomUUID().toString().substring(0, 8);
        this.data = JourneyDataBuilder.forJourney(journeyId);
    }

    /** Shorthand accessor — {@code ctx.data().cartItems(3)} etc. */
    public JourneyDataBuilder data() {
        return data;
    }

    // ── runtime state (written by step methods after API calls succeed) ──────────

    /** Bearer access token for the authenticated user, set by UserSteps.authenticate. */
    @Getter @Setter private String authToken;

    /** The authenticated user's id, set by UserSteps.authenticate. */
    @Getter @Setter private Integer userId;

    /** Id of the cart created in this journey, set by CartSteps.createCart. */
    @Getter @Setter private Integer cartId;

    // ── leased fixtures + created resources (for cleanup) ────────────────────────

    private final List<TestAccount> leasedAccounts = new ArrayList<>();
    private final List<Integer> createdCartIds = new ArrayList<>();

    /** Registers a leased account so {@link JourneyCleanup} returns it to the pool. */
    public void registerAccount(TestAccount account) {
        leasedAccounts.add(account);
    }

    public List<TestAccount> getLeasedAccounts() {
        return Collections.unmodifiableList(leasedAccounts);
    }

    /** Tracks a created cart id so {@link JourneyCleanup} can delete it. */
    public void registerCreatedCart(Integer cartId) {
        createdCartIds.add(cartId);
    }

    public List<Integer> getCreatedCartIds() {
        return Collections.unmodifiableList(createdCartIds);
    }
}
