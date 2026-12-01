package com.fooddash.web;

import com.fooddash.model.AuthenticatedUser;
import com.fooddash.model.UserRole;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Set;

@Component
public class ApiSecurityInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String method = request.getMethod();
        if (path.equals("/api/auth/login") || path.equals("/api/auth/session")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        AuthenticatedUser user = session == null
                ? null
                : (AuthenticatedUser) session.getAttribute(AuthSessionAttributes.USER);
        if (method.equals("GET")) {
            if (path.equals("/api/orders") || path.startsWith("/api/orders/")) {
                return user == null ? reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Sign in to view orders.") : true;
            }
            return true;
        }
        if (user == null) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED, "Sign in to continue.");
        }
        if (!hasValidCsrfToken(request, session)) {
            return reject(response, HttpServletResponse.SC_FORBIDDEN, "Request verification failed. Reload and try again.");
        }

        if (path.equals("/api/auth/logout") && method.equals("POST")) {
            return true;
        }
        if (path.equals("/api/restaurants") && method.equals("POST")) {
            return requireRole(response, user, Set.of(UserRole.ADMIN));
        }
        if (path.matches("/api/restaurants/\\d+")
                && Set.of("PUT", "DELETE").contains(method)) {
            return requireRole(response, user, Set.of(UserRole.ADMIN));
        }
        if (path.matches("/api/restaurants/\\d+/menu-items(?:/\\d+)?")
                && Set.of("POST", "PUT", "DELETE").contains(method)) {
            return requireRole(response, user, Set.of(UserRole.ADMIN, UserRole.RESTAURANT_STAFF));
        }
        if (path.equals("/api/orders") && method.equals("POST")) {
            return requireRole(response, user, Set.of(UserRole.CUSTOMER));
        }
        if (path.matches("/api/orders/\\d+/cancel") && method.equals("POST")) {
            return requireRole(response, user, Set.of(UserRole.ADMIN, UserRole.CUSTOMER));
        }
        if (path.matches("/api/orders/\\d+/status") && method.equals("PATCH")) {
            return requireRole(response, user, Set.of(UserRole.ADMIN, UserRole.RESTAURANT_STAFF));
        }
        return reject(response, HttpServletResponse.SC_FORBIDDEN, "This role cannot perform that action.");
    }

    private boolean hasValidCsrfToken(HttpServletRequest request, HttpSession session) {
        String expected = (String) session.getAttribute(AuthSessionAttributes.CSRF_TOKEN);
        String provided = request.getHeader("X-CSRF-Token");
        if (expected == null || provided == null) return false;
        try {
            return MessageDigest.isEqual(
                    MessageDigest.getInstance("SHA-256").digest(expected.getBytes(StandardCharsets.UTF_8)),
                    MessageDigest.getInstance("SHA-256").digest(provided.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    private boolean requireRole(HttpServletResponse response, AuthenticatedUser user, Set<UserRole> roles)
            throws IOException {
        return roles.contains(user.getRole())
                || reject(response, HttpServletResponse.SC_FORBIDDEN, "This role cannot perform that action.");
    }

    private boolean reject(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\",\"fieldErrors\":{}}");
        return false;
    }
}