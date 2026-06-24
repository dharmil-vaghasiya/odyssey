package com.example.odyssey.base;

import com.example.odyssey.auth.AuthManager;
import com.example.odyssey.clients.ProductClient;
import com.example.odyssey.clients.UserClient;
import com.example.odyssey.config.ConfigManager;
import com.example.odyssey.registry.AccountPool;
import com.example.odyssey.registry.TestAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

/**
 * Base class for single-endpoint API tests (the "unit" level of API testing).
 *
 * <p>Distinct from {@link BaseJourneyTest}, which drives multi-step end-to-end
 * flows. These tests target one endpoint at a time and share a single
 * suite-level bearer token so they stay fast and focused.
 *
 * <p>Shared client instances are stateless and safe for parallel use — REST
 * Assured copies the base spec on every {@code given(spec)} call.
 */
public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    protected static UserClient    userClient;
    protected static ProductClient productClient;

    /** A bearer token shared by all single-endpoint tests in the suite. */
    private static String suiteToken;

    @BeforeSuite(alwaysRun = true)
    public void suiteSetUp() {
        log.info("=== Odyssey API test suite starting ===");

        ConfigManager.getInstance().load();
        AuthManager.getInstance().init();

        userClient    = new UserClient();
        productClient = new ProductClient();

        // Authenticate once for the whole suite using any pooled account.
        TestAccount account = AccountPool.getInstance().lease();
        suiteToken = AuthManager.getInstance().login(account).getAccessToken();

        log.info("Environment : {}", ConfigManager.getInstance().getEnvironment());
        log.info("Base URL    : {}", ConfigManager.getInstance().getRequired("base.url"));
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTearDown() {
        log.info("=== Odyssey API test suite finished ===");
    }

    /** The shared suite bearer token. */
    protected String token() {
        return suiteToken;
    }

    /** Config shortcut. */
    protected String config(String key) {
        return ConfigManager.getInstance().getRequired(key);
    }
}
