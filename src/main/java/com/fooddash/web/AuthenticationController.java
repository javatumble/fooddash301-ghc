package com.fooddash.web;

import com.fooddash.model.AuthenticatedUser;
import com.fooddash.service.DemoAuthenticationService;
import com.fooddash.web.dto.LoginRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {
    private final DemoAuthenticationService authenticationService;

    public AuthenticationController(DemoAuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, Object>> getSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        AuthenticatedUser user = session == null
                ? null
                : (AuthenticatedUser) session.getAttribute(AuthSessionAttributes.USER);
        String csrfToken = session == null
                ? null
                : (String) session.getAttribute(AuthSessionAttributes.CSRF_TOKEN);
        return ResponseEntity.ok(sessionPayload(user, csrfToken));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest) {
        AuthenticatedUser user = authenticationService.authenticate(request.getUsername(), request.getPassword());
        HttpSession session = servletRequest.getSession(false);
        if (session == null) {
            session = servletRequest.getSession(true);
        } else {
            servletRequest.changeSessionId();
        }
        String csrfToken = UUID.randomUUID().toString();
        session.setAttribute(AuthSessionAttributes.USER, user);
        session.setAttribute(AuthSessionAttributes.CSRF_TOKEN, csrfToken);
        return ResponseEntity.ok(sessionPayload(user, csrfToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    private Map<String, Object> sessionPayload(AuthenticatedUser user, String csrfToken) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("authenticated", user != null);
        if (user != null) {
            payload.put("username", user.getUsername());
            payload.put("displayName", user.getDisplayName());
            payload.put("role", user.getRole().name());
            payload.put("customerId", user.getCustomerId());
            payload.put("csrfToken", csrfToken);
        }
        return payload;
    }
}