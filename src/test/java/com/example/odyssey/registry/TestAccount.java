package com.example.odyssey.registry;

import lombok.Getter;

/**
 * A single pre-seeded account that can authenticate against the target API.
 *
 * <p><b>Why a fixed account, not a generated one?</b> The login endpoint only
 * accepts credentials that already exist in the backend's user store — you cannot
 * invent a username/password pair and expect it to authenticate. (In a real
 * project this is the same constraint as test devices that must be pre-registered
 * in a master registry, or seed users provisioned by an environment setup script.)
 *
 * <p>Instances are owned by {@link AccountPool} and leased to one journey at a
 * time so parallel journeys never operate as the same user.
 */
@Getter
public class TestAccount {

    private final String username;
    private final String password;

    /** The numeric user id this account resolves to (used to scope carts, etc.). */
    private final int userId;

    /**
     * Thread name currently holding this lease — {@code null} when available.
     * Set by {@link AccountPool} for diagnostics only; availability is governed by
     * the pool's {@link java.util.concurrent.BlockingQueue}, not this field.
     */
    private volatile String leasedByThread;

    public TestAccount(String username, String password, int userId) {
        this.username = username;
        this.password = password;
        this.userId = userId;
    }

    // Package-private — only AccountPool sets this.
    void setLeasedByThread(String threadName) {
        this.leasedByThread = threadName;
    }

    @Override
    public String toString() {
        return String.format("TestAccount[username=%s, userId=%d]", username, userId);
    }
}
