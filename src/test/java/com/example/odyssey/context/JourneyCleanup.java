package com.example.odyssey.context;

import com.example.odyssey.clients.CartClient;
import com.example.odyssey.registry.AccountPool;
import com.example.odyssey.registry.TestAccount;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Guaranteed teardown for a journey. Runs from {@code @AfterMethod(alwaysRun = true)}
 * so it executes even when the test fails part-way through.
 *
 * <p>Order matters and mirrors a real cleanup: first delete the resources this
 * journey created (so they don't pile up), then release the leased account back to
 * the pool (so a waiting parallel journey can proceed). Each step is best-effort and
 * logged — a cleanup failure must never mask the actual test result.
 */
public class JourneyCleanup {

    private static final Logger log = LoggerFactory.getLogger(JourneyCleanup.class);

    private final CartClient cartClient;
    private final AccountPool accountPool;

    public JourneyCleanup(CartClient cartClient, AccountPool accountPool) {
        this.cartClient = cartClient;
        this.accountPool = accountPool;
    }

    public void purge(JourneyContext ctx) {
        log.info("[{}] Starting journey cleanup", ctx.getJourneyId());

        // 1. Delete carts created during the journey.
        if (ctx.getAuthToken() != null) {
            for (Integer cartId : ctx.getCreatedCartIds()) {
                try {
                    Response response = cartClient.deleteCart(cartId, ctx.getAuthToken());
                    log.info("[{}] Deleted cart {} (status {})",
                            ctx.getJourneyId(), cartId, response.statusCode());
                } catch (Exception e) {
                    log.warn("[{}] Failed to delete cart {}", ctx.getJourneyId(), cartId, e);
                }
            }
        }

        // 2. Release leased accounts — unblocks waiting parallel journeys.
        for (TestAccount account : ctx.getLeasedAccounts()) {
            try {
                accountPool.release(account);
                log.info("[{}] Released account {}", ctx.getJourneyId(), account.getUsername());
            } catch (Exception e) {
                log.warn("[{}] Failed to release account {}", ctx.getJourneyId(), account.getUsername(), e);
            }
        }

        log.info("[{}] Journey cleanup complete", ctx.getJourneyId());
    }
}
