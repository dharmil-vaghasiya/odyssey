package com.example.odyssey.models.response.user;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Paginated envelope returned by {@code GET /users} and {@code GET /users/search}.
 *
 * <p>The {@code total / skip / limit} trio is the standard pagination shape used
 * across the DummyJSON list endpoints.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserListResponse {

    @JsonProperty("users")
    private List<UserResponse> users;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("skip")
    private Integer skip;

    @JsonProperty("limit")
    private Integer limit;
}
