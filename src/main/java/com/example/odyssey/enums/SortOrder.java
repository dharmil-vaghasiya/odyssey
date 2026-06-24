package com.example.odyssey.enums;

/**
 * Sort direction for list endpoints (e.g. {@code GET /products?sortBy=price&order=asc}).
 *
 * <p>Demonstrates the project-wide enum convention: a type-safe Java constant that
 * carries the exact lowercase string the API expects via {@link #wireValue()}.
 * Tests reference {@code SortOrder.ASC}; the client serializes {@code "asc"}.
 */
public enum SortOrder {
    ASC("asc"),
    DESC("desc");

    private final String wire;

    SortOrder(String wire) {
        this.wire = wire;
    }

    public String wireValue() {
        return wire;
    }
}
