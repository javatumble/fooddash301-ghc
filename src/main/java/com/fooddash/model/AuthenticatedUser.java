package com.fooddash.model;

public class AuthenticatedUser {
    private final String username;
    private final String displayName;
    private final UserRole role;
    private final Long customerId;

    public AuthenticatedUser(String username, String displayName, UserRole role, Long customerId) {
        this.username = username;
        this.displayName = displayName;
        this.role = role;
        this.customerId = customerId;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public UserRole getRole() {
        return role;
    }

    public Long getCustomerId() {
        return customerId;
    }
}