package com.example.odyssey.registry;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Singleton pool of pre-seeded accounts that can authenticate against the API.
 *
 * <h3>Why this exists</h3>
 * The backend only authenticates credentials that already exist in its user store.
 * Tests cannot mint arbitrary logins, so this pool manages which seeded accounts
 * are currently in use, handing each journey its own identity and preventing two
 * parallel journeys from mutating the same user's data at the same time.
 *
 * <p>This is the generic version of any "leased fixture" pattern — pre-registered
 * device serials, provisioned tenants, reserved phone numbers, etc.
 *
 * <h3>Thread safety</h3>
 * Backed by a {@link BlockingQueue}. {@link #lease()} blocks up to
 * {@link #LEASE_TIMEOUT_SECONDS} seconds for an account to free up (so journeys
 * queue rather than fail under high parallelism); {@link #release(TestAccount)}
 * returns it immediately.
 *
 * <h3>How to add accounts</h3>
 * Add verified {@code (username, password, userId)} rows to {@link #CATALOG}. They
 * must be real, working logins in every environment the suite targets. The sample
 * rows below are the public DummyJSON demo users (password = username + "pass").
 */
public class AccountPool {

    private static final int LEASE_TIMEOUT_SECONDS = 120;

    private static volatile AccountPool instance;

    /** Verified seed accounts. Must authenticate in every targeted environment. */
    private static final List<TestAccount> CATALOG = List.of(
            new TestAccount("emilys",     "emilyspass",     1),
            new TestAccount("michaelw",   "michaelwpass",   2),
            new TestAccount("sophiab",    "sophiabpass",    3),
            new TestAccount("jamesd",     "jamesdpass",     4),
            new TestAccount("emmaj",      "emmajpass",      5),
            new TestAccount("oliviaw",    "oliviawpass",    6),
            new TestAccount("alexanderj", "alexanderjpass", 7),
            new TestAccount("avat",       "avatpass",       8)
    );

    private final BlockingQueue<TestAccount> available = new LinkedBlockingQueue<>(CATALOG);

    private AccountPool() {}

    public static AccountPool getInstance() {
        if (instance == null) {
            synchronized (AccountPool.class) {
                if (instance == null) {
                    instance = new AccountPool();
                }
            }
        }
        return instance;
    }

    /**
     * Leases an available account, blocking up to {@link #LEASE_TIMEOUT_SECONDS}
     * seconds for one to be returned by another journey.
     *
     * @throws NoAvailableAccountException if none becomes available within the timeout
     */
    public TestAccount lease() {
        try {
            TestAccount account = available.poll(LEASE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (account == null) {
                throw new NoAvailableAccountException(
                        "No account available after " + LEASE_TIMEOUT_SECONDS
                                + "s. Add more rows to AccountPool.CATALOG or lower parallelism.");
            }
            account.setLeasedByThread(Thread.currentThread().getName());
            return account;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Account lease interrupted", e);
        }
    }

    /**
     * Returns an account to the pool. Always called from {@code @AfterMethod} via
     * {@link com.example.odyssey.context.JourneyCleanup} — even when the test fails.
     */
    public void release(TestAccount account) {
        account.setLeasedByThread(null);
        available.add(account);
    }

    public static class NoAvailableAccountException extends RuntimeException {
        public NoAvailableAccountException(String message) {
            super(message);
        }
    }
}
