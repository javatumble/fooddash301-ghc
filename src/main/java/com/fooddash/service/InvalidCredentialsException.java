package com.fooddash.service;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Username or password is incorrect.");
    }
}