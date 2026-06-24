package com.example.odyssey.base;

import com.example.odyssey.auth.AuthManager;
import com.example.odyssey.clients.CartClient;
import com.example.odyssey.clients.ProductClient;
import com.example.odyssey.clients.UserClient;
import com.example.odyssey.config.ConfigManager;
import com.example.odyssey.context.JourneyCleanup;
import com.example.odyssey.context.JourneyContext;
import com.example.odyssey.registry.AccountPool;
import com.example.odyssey.steps.CartSteps;
import com.example.odyssey.steps.ProductSteps;
import com.example.odyssey.steps.UserSteps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Base class for all end-to-end journey tests.
 *
 * <p>Journey tests need more scaffolding than {@link BaseTest}:
 * <ul>
 *   <li>A fresh {@link JourneyContext} per test method (not per suite).</li>
 *   <li>Step classes wired with clients.</li>
 *   <li>Guaranteed teardown via {@link JourneyCleanup} — runs even if the test fails.</li>
 * </ul>
 *
 * <h3>Parallel safety</h3>
 * Each journey leases its own account from {@link AccountPool} and keeps all state in
 * its own {@code JourneyContext} — no shared mutable state between journeys, so the
 * suite is safe to run with {@code parallel="classes"}.
 */
public abstract class BaseJourneyTest {

    protected static final Logger log = LoggerFactory.getLogger(BaseJourneyTest.class);

    private final String journeyPrefix;

    protected BaseJourneyTest(String journeyPrefix) {
        this.journeyPrefix = journeyPrefix;
    }

    // ── Shared clients (stateless, reusable across journeys) ─────────────────────
    protected static UserClient    userClient;
    protected static ProductClient productClient;
    protected static CartClient    cartClient;

    // ── Per-test state ───────────────────────────────────────────────────────────

    /** Fresh context for each test method. */
    protected JourneyContext ctx;

    // ── Step instances (per-test) ─────────────────────────────────────────────────
    protected UserSteps    userSteps;
    protected ProductSteps productSteps;
    protected CartSteps    cartSteps;

    private JourneyCleanup cleanup;

    // ── Suite-level setup (runs once) ──────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void suiteSetUp() {
        ConfigManager.getInstance().load();
        AuthManager.getInstance().init();

        userClient    = new UserClient();
        productClient = new ProductClient();
        cartClient    = new CartClient();

        log.info("Journey test suite initialized — env: {}", ConfigManager.getInstance().getEnvironment());
    }

    // ── Per-test setup ──────────────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void initJourney() {
        ctx = new JourneyContext(journeyPrefix);

        userSteps    = new UserSteps(userClient);
        productSteps = new ProductSteps(productClient);
        cartSteps    = new CartSteps(cartClient);

        cleanup = new JourneyCleanup(cartClient, AccountPool.getInstance());

        log.info("Journey started: {}", ctx.getJourneyId());
    }

    // ── Per-test teardown ─────────────────────────────────────────────────────────────

    @AfterMethod(alwaysRun = true)
    public void tearDownJourney() {
        if (ctx != null) {
            cleanup.purge(ctx);
            log.info("Journey cleaned up: {}", ctx.getJourneyId());
        }
    }
}
