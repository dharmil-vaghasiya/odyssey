package com.example.odyssey.journeys;

import com.example.odyssey.base.BaseJourneyTest;
import com.example.odyssey.models.response.auth.LoginResponse;
import com.example.odyssey.models.response.user.UserResponse;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * J03 — Authentication and profile.
 *
 * <p>The smallest meaningful journey: authenticate, then confirm the session's
 * profile is internally consistent. Useful as a template for the simplest kind of
 * end-to-end flow and as a quick health check of the auth path.
 */
@Epic("E2E Journeys")
@Feature("J03 - Auth and Profile")
public class J03_AuthAndProfileTest extends BaseJourneyTest {

    public J03_AuthAndProfileTest() {
        super("J03");
    }

    @Test(groups = {"journey"})
    public void user_authenticates_andProfileIsConsistent() {

        // ── 1. Authenticate and capture the identity returned by login.
        LoginResponse auth = userSteps.authenticate(ctx);

        // ── 2. Fetch the profile and assert it matches the authenticated identity.
        UserResponse profile = userSteps.getCurrentUser(ctx);
        userSteps.assertProfileMatchesAuth(profile, auth);

        // ── 3. Sanity-check a couple of profile invariants.
        assertThat(profile.getEmail()).as("email is present").contains("@");
        assertThat(profile.getId()).as("user id is positive").isPositive();
    }
}
