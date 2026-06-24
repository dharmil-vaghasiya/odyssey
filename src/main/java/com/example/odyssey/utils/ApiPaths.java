package com.example.odyssey.utils;

/**
 * All API path templates as constants, grouped by resource.
 *
 * <p>Path parameters use the REST Assured template syntax: {@code {paramName}}.
 * Keeping every route in one place means a backend rename is a one-line change here,
 * not a hunt across dozens of client methods.
 *
 * <p><b>Naming convention:</b>
 * <ul>
 *   <li>Plural collection name for the collection root (e.g. {@code USERS}, {@code PRODUCTS}).</li>
 *   <li>Singular resource + qualifier when scoped to one resource
 *       (e.g. {@code USER_BY_ID}, {@code CART_BY_USER}).</li>
 * </ul>
 *
 * <p>Usage in clients:
 * <pre>{@code
 * authed(token).pathParam("cartId", id).get(ApiPaths.CART_BY_ID);
 * }</pre>
 *
 * <p>Routes target the public <a href="https://dummyjson.com/docs">DummyJSON</a> API
 * so the sample suite runs against a real, free service out of the box.
 */
public final class ApiPaths {

    private ApiPaths() {}

    // ── Auth ─────────────────────────────────────────────────────────────────
    public static final String AUTH_LOGIN   = "/auth/login";
    public static final String AUTH_ME      = "/auth/me";
    public static final String AUTH_REFRESH = "/auth/refresh";

    // ── Users ────────────────────────────────────────────────────────────────
    public static final String USERS        = "/users";
    public static final String USER_BY_ID   = "/users/{userId}";
    public static final String USERS_ADD    = "/users/add";
    public static final String USERS_SEARCH = "/users/search";

    // ── Products (the catalog) ─────────────────────────────────────────────────
    public static final String PRODUCTS            = "/products";
    public static final String PRODUCT_BY_ID       = "/products/{productId}";
    public static final String PRODUCTS_SEARCH     = "/products/search";
    public static final String PRODUCTS_CATEGORIES = "/products/categories";

    // ── Carts (user-owned collection of products) ──────────────────────────────
    public static final String CARTS        = "/carts";
    public static final String CART_BY_ID   = "/carts/{cartId}";
    public static final String CARTS_ADD    = "/carts/add";
    public static final String CART_BY_USER = "/carts/user/{userId}";
}
