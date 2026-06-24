package com.example.odyssey.auth;

import com.example.odyssey.clients.AuthClient;
import com.example.odyssey.models.request.auth.LoginRequest;
import com.example.odyssey.models.response.auth.LoginResponse;
import com.example.odyssey.registry.TestAccount;
import com.example.odyssey.utils.ResponseAssertions;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Central singleton for authentication.
 *
 * <p>Orchestrates the login call: delegates HTTP to {@link AuthClient}, asserts the
 * response via {@link ResponseAssertions}, and returns a parsed {@link LoginResponse}.
 *
 * <p>Mirrors the Steps-layer contract — the client does HTTP, this class asserts and
 * returns a usable result — so authentication has the same shape as every other
 * domain even though it isn't tied to a single journey.
 */
public class AuthManager {

    private static final Logger log = LoggerFactory.getLogger(AuthManager.class);
    private static volatile AuthManager instance;

    private final AuthClient authClient = new AuthClient();

    private AuthManager() {}

    public static AuthManager getInstance() {
        if (instance == null) {
            synchronized (AuthManager.class) {
                if (instance == null) {
                    instance = new AuthManager();
                }
            }
        }
        return instance;
    }

    /** Called once in {@code @BeforeSuite} to initialize auth infrastructure. */
    public void init() {
        log.info("Initializing AuthManager");
    }

    /** Logs in with the given leased account and returns the parsed auth result. */
    public LoginResponse login(TestAccount account) {
        LoginRequest request = LoginRequest.builder()
                .username(account.getUsername())
                .password(account.getPassword())
                .expiresInMins(30)
                .build();

        Response response = authClient.login(request);
        ResponseAssertions.assertStatus(response, 200, "Login for user: " + account.getUsername());

        LoginResponse auth = response.as(LoginResponse.class);
        assertThat(auth.getAccessToken())
                .as("login response missing accessToken for user: %s", account.getUsername())
                .isNotBlank();

        log.info("Login successful for user: {} (id {})", auth.getUsername(), auth.getId());
        return auth;
    }
}
