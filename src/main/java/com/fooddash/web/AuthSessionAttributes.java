package com.fooddash.web;

public final class AuthSessionAttributes {
    public static final String USER = "fooddash.authenticatedUser";
    public static final String CSRF_TOKEN = "fooddash.csrfToken";

    private AuthSessionAttributes() {
    }
}