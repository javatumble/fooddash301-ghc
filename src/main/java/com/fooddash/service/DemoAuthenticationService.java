package com.fooddash.service;

import com.fooddash.model.AuthenticatedUser;
import com.fooddash.model.UserRole;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class DemoAuthenticationService {
    private static final Map<String, DemoAccount> ACCOUNTS = Map.of(
            "admin", new DemoAccount("admin123", "FoodDash Admin", UserRole.ADMIN, null),
            "staff", new DemoAccount("staff123", "Restaurant Staff", UserRole.RESTAURANT_STAFF, null),
            "sam", new DemoAccount("sam123", "Sam Rivera", UserRole.CUSTOMER, 1L));

    public AuthenticatedUser authenticate(String username, String password) {
        DemoAccount account = ACCOUNTS.get(username);
        if (account == null || !account.password().equals(password)) {
            throw new InvalidCredentialsException();
        }
        return new AuthenticatedUser(username, account.displayName(), account.role(), account.customerId());
    }

    private record DemoAccount(String password, String displayName, UserRole role, Long customerId) {
    }
}