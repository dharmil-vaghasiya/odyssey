package com.example.odyssey.tests.user;

import com.example.odyssey.base.BaseTest;
import com.example.odyssey.models.request.user.CreateUserRequest;
import com.example.odyssey.models.response.user.UserResponse;
import com.example.odyssey.utils.ResponseAssertions;
import com.example.odyssey.utils.TestDataFactory;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Single-endpoint test for {@code POST /users/add}.
 *
 * <p>Shows the JSON-template → factory → request flow: the static payload lives in
 * {@code testdata/user/create-user.json}, {@link TestDataFactory} loads it and makes
 * the {@code username}/{@code email} unique per run, and the client posts it.
 */
@Feature("Users")
public class CreateUserTest extends BaseTest {

    @Test(groups = {"regression", "users"})
    @Story("POST /users/add creates a user and echoes the submitted fields")
    public void createUser_validPayload_returns201() {
        CreateUserRequest request = TestDataFactory.createUserRequest();

        Response response = userClient.createUser(request, token());
        ResponseAssertions.assertStatus(response, 201, "POST /users/add");

        UserResponse created = response.as(UserResponse.class);
        assertThat(created.getId()).as("new user id").isNotNull();
        assertThat(created.getFirstName()).as("first name echoed").isEqualTo(request.getFirstName());
        assertThat(created.getUsername()).as("username echoed").isEqualTo(request.getUsername());
    }
}
