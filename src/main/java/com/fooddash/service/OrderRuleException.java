package com.fooddash.service;

public class OrderRuleException extends RuntimeException {
    public OrderRuleException(String message) {
        super(message);
    }
}