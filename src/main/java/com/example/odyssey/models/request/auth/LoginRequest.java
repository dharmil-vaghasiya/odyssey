package com.example.odyssey.models.request.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Credentials for {@code POST /auth/login}.
 *
 * <p>Mirror of how a real project models an auth payload: a Lombok {@code @Builder}
 * keeps construction readable at the call site, while {@code @JsonProperty} pins the
 * exact wire names regardless of Java field naming.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginRequest {

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    /** Optional token lifetime; the API defaults to 60 if omitted. */
    @JsonProperty("expiresInMins")
    private Integer expiresInMins;
}
