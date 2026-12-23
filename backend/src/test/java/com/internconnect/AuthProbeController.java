package com.internconnect;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stand-in endpoints mirroring the real API paths, so AuthEndpointAccessRulesTest can prove which of them
 * the security chain lets through without a session. Test sources only.
 */
@RestController
@RequestMapping("/api/v1")
public class AuthProbeController {

    @PostMapping("/auth/register")
    public ResponseEntity<Void> register() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/login")
    public ResponseEntity<Void> login() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/login/verify-otp")
    public ResponseEntity<Void> verifyOtp() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/refresh")
    public ResponseEntity<Void> refresh() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/recovery/request")
    public ResponseEntity<Void> recoveryRequest() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/recovery/reset")
    public ResponseEntity<Void> recoveryReset() { return ResponseEntity.ok().build(); }

    @PostMapping("/auth/password/change")
    public ResponseEntity<Void> passwordChange() { return ResponseEntity.ok().build(); }

    @GetMapping("/admin/ping")
    public ResponseEntity<Void> adminPing() { return ResponseEntity.ok().build(); }

    @GetMapping("/students/me")
    public ResponseEntity<Void> studentMe() { return ResponseEntity.ok().build(); }
}
