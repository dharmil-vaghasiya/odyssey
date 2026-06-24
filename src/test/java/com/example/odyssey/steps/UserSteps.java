package com.example.odyssey.steps;

import com.example.odyssey.auth.AuthManager;
import com.example.odyssey.clients.UserClient;
import com.example.odyssey.context.JourneyContext;
import com.example.odyssey.models.response.auth.LoginResponse;
import com.example.odyssey.models.response.user.UserResponse;
import com.example.odyssey.registry.AccountPool;
import com.example.odyssey.registry.TestAccount;
import com.example.odyssey.utils.ResponseAssertions;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Journey step definitions for the User / Auth domain.
 *
 * <h3>Step contract</h3>
 * Every step method:
 * <ol>
 *   <li>Makes the API call(s).</li>
 *   <li>Asserts success immediately — silent failures are not allowed.</li>
 *   <li>Writes results back to {@link JourneyContext} — callers read from ctx.</li>
 * </ol>
 *
 * <p>Steps are verbs, not thin wrappers. {@code authenticate()} leases an account,
 * logs in, and stores the token + user id; the journey never needs to know the
 * internal sequence.
 */
public class UserSteps {

    private final UserClient userClient;

    public UserSteps(UserClient userClient) {
        this.userClient = userClient;
    }

    /**
     * Leases a pooled account, authenticates it, and stores the access token and
     * user id in the journey context. Each journey gets its own account so parallel
     * journeys never act as the same user.
     */
    @Step("UserSteps: lease an account and authenticate")
    public LoginResponse authenticate(JourneyContext ctx) {
        TestAccount account = AccountPool.getInstance().lease();
        ctx.registerAccount(account);

        LoginResponse auth = AuthManager.getInstance().login(account);

        ctx.setAuthToken(auth.getAccessToken());
        ctx.setUserId(auth.getId());
        return auth;
    }

    /** Fetches the signed-in user's profile via {@code GET /users/{id}}. */
    @Step("UserSteps: get current user profile")
    public UserResponse getCurrentUser(JourneyContext ctx) {
        Response response = userClient.getUserById(ctx.getUserId(), ctx.getAuthToken());
        ResponseAssertions.assertStatus(response, 200, "Get current user profile");
        return response.as(UserResponse.class);
    }

    @Step("UserSteps: assert profile matches the authenticated identity")
    public void assertProfileMatchesAuth(UserResponse profile, LoginResponse auth) {
        assertThat(profile.getId()).as("user id").isEqualTo(auth.getId());
        assertThat(profile.getUsername()).as("username").isEqualTo(auth.getUsername());
        assertThat(profile.getEmail()).as("email").isEqualTo(auth.getEmail());
        assertThat(profile.getFirstName()).as("first name").isEqualTo(auth.getFirstName());
    }
}
