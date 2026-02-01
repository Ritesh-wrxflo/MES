package com.mes.common.security;

import com.mes.common.context.TenantContext;
import com.mes.common.context.UserContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter that extracts tenant_id and access flags from JWT
 * token.
 * Populates TenantContext, UserContext, and MDC for logging.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    @Value("${jwt.secret-key}")
    private String jwtSecretKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractToken(request);

        if (token != null) {
            try {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(jwtSecretKey.getBytes())
                        .build()
                        .parseClaimsJws(token)
                        .getBody();

                // Extract custom claims
                String tenantId = claims.get("tenant_id", String.class);
                Boolean accessInventory = claims.get("access_inventory", Boolean.class);
                Boolean accessLogistics = claims.get("access_logistics", Boolean.class);
                Boolean accessDigitalFactory = claims.get("access_digital_factory", Boolean.class);
                String roleType = claims.get("role_type", String.class);

                // Set TenantContext
                TenantContext.setTenantId(tenantId);

                // Set UserContext
                UserContext userContext = new UserContext();
                userContext.setTenantId(tenantId);
                userContext.setAccessInventory(Boolean.TRUE.equals(accessInventory));
                userContext.setAccessLogistics(Boolean.TRUE.equals(accessLogistics));
                userContext.setAccessDigitalFactory(Boolean.TRUE.equals(accessDigitalFactory));
                userContext.setRoleType(roleType);
                UserContext.set(userContext);

                // Push to MDC for logging
                MDC.put("tenant_id", tenantId != null ? tenantId : "unknown");
                MDC.put("role_type", roleType != null ? roleType : "unknown");

            } catch (Exception e) {
                // Invalid token - let Spring Security handle it
                logger.warn("Failed to decode JWT token", e);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            // Cleanup
            TenantContext.clear();
            UserContext.clear();
            MDC.clear();
        }
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
