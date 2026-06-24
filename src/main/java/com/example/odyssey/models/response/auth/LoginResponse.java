package com.example.odyssey.models.response.auth;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Response from {@code POST /auth/login}.
 *
 * <p>The {@code accessToken} is this framework's analogue of an OAuth/Firebase
 * bearer token — every authenticated request carries it.
 *
 * <p>{@code @JsonIgnoreProperties(ignoreUnknown = true)} is applied to every
 * response model so the suite keeps working when the backend adds new fields.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {

    @JsonProperty("id")
    private Integer id;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;

    @JsonProperty("firstName")
    private String firstName;

    @JsonProperty("lastName")
    private String lastName;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("image")
    private String image;

    @JsonProperty("accessToken")
    private String accessToken;

    @JsonProperty("refreshToken")
    private String refreshToken;
}
