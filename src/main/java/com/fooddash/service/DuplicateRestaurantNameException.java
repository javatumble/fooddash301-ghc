package com.fooddash.service;

public class DuplicateRestaurantNameException extends RuntimeException {
    public DuplicateRestaurantNameException(String name) {
        super("A restaurant named '" + name + "' already exists.");
    }
}