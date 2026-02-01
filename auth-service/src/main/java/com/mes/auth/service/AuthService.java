package com.mes.auth.service;

import com.mes.auth.dto.LoginRequest;
import com.mes.auth.dto.LoginResponse;
import com.mes.auth.entity.Organization;
import com.mes.auth.entity.User;
import com.mes.auth.exception.AuthenticationException;
import com.mes.auth.repository.OrganizationRepository;
import com.mes.auth.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

/**
 * Service for generating JWT tokens with custom claims for multi-tenancy.
 * Supports role-based authentication:
 * - Super Admin (role_type = 1, tenant_id = null): Can access any tenant via
 * X-Org-Name header
 * - Admin (role_type = 2, tenant_id = org-prefix): Restricted to assigned
 * tenant
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.secret-key}")
    private String jwtSecretKey;

    /**
     * Authenticates a user with role-based tenant access.
     * 
     * @param loginRequest  Login credentials with username and password
     * @param orgUuidHeader Organization UUID from X-Org-Name header (required for
     *                      Super Admin)
     * @return LoginResponse containing JWT token and user details
     * @throws AuthenticationException if credentials are invalid
     */
    public LoginResponse authenticate(LoginRequest loginRequest, String orgUuidHeader) {
        // Validate input
        if (loginRequest.getUsername() == null || loginRequest.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }

        // Find user by username
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new AuthenticationException("Invalid credentials"));

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new AuthenticationException("Invalid credentials");
        }

        Organization organization;

        // Check if Super Admin (tenant_id is null)
        if (user.getTenantId() == null) {
            // Super Admin: must provide X-Org-Name header
            if (orgUuidHeader == null || orgUuidHeader.isBlank()) {
                throw new AuthenticationException("Super Admin must provide X-Org-Name header with organization UUID");
            }

            // Parse UUID and look up organization
            UUID orgUuid;
            try {
                orgUuid = UUID.fromString(orgUuidHeader);
            } catch (IllegalArgumentException e) {
                throw new AuthenticationException("Invalid organization UUID format");
            }

            organization = organizationRepository.findByUuid(orgUuid)
                    .orElseThrow(() -> new AuthenticationException("Invalid organization"));

        } else {
            // Admin: use assigned tenant
            organization = organizationRepository.findByOrgPrefix(user.getTenantId())
                    .orElseThrow(() -> new AuthenticationException("Organization not found for assigned tenant"));

            // Optional: Validate if X-Org-Name header is provided, it must match assigned
            // tenant
            if (orgUuidHeader != null && !orgUuidHeader.isBlank()) {
                if (!organization.getUuid().toString().equalsIgnoreCase(orgUuidHeader)) {
                    throw new AuthenticationException("Cannot access different organization than assigned tenant");
                }
            }
        }

        // Generate JWT token with selected/assigned organization
        String token = generateToken(user, organization);

        return new LoginResponse(token, organization.getOrgPrefix(), user.getUsername());
    }

    public String generateToken(User user, Organization organization) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + 8 * 3600000); // 8 hours

        return Jwts.builder()
                .setIssuer("mes-auth-service")
                .setIssuedAt(now)
                .setExpiration(expiration)
                .setSubject(user.getUsername())
                // Custom claims for multi-tenancy and access control
                .claim("tenant_id", organization.getOrgPrefix() != null ? organization.getOrgPrefix() : "unknown")
                .claim("access_inventory", user.isAccessInventory())
                .claim("access_logistics", user.isAccessLogistics())
                .claim("access_digital_factory", user.isAccessDigitalFactory())
                .claim("role_type", user.getRoleType() != null ? user.getRoleType() : "0")
                .signWith(SignatureAlgorithm.HS256, jwtSecretKey.getBytes())
                .compact();
    }
}
