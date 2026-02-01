package com.mes.auth.controller;

import com.mes.auth.dto.LoginRequest;
import com.mes.auth.dto.LoginResponse;
import com.mes.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticates a user and returns a JWT token.
     * - Super Admin: Must provide X-Org-Name header with organization UUID
     * - Admin: Uses assigned tenant automatically
     * 
     * @param orgUuid      Organization UUID from X-Org-Name header (required for
     *                     Super Admin)
     * @param loginRequest Login credentials containing username and password
     * @return LoginResponse with JWT token, tenantId, and username
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestHeader(value = "X-Org-Name", required = false) String orgUuid,
            @RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.authenticate(loginRequest, orgUuid);
        return ResponseEntity.ok(response);
    }
}
