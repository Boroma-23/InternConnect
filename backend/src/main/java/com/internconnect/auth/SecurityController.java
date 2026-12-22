package com.internconnect.auth;

import com.internconnect.common.ApiException;
import com.internconnect.common.ApiResponse;
import com.internconnect.common.AuditService;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/security")
public class SecurityController {
    private final LoginHistoryRepository historyRepo;
    private final SessionRepository sessionRepo;
    private final TrustedDeviceRepository deviceRepo;
    private final AuditService audit;

    public SecurityController(LoginHistoryRepository historyRepo, SessionRepository sessionRepo,
                              TrustedDeviceRepository deviceRepo, AuditService audit) {
        this.historyRepo = historyRepo;
        this.sessionRepo = sessionRepo;
        this.deviceRepo = deviceRepo;
        this.audit = audit;
    }

    @GetMapping("/login-history")
    public ApiResponse<List<LoginHistory>> loginHistory(@AuthenticationPrincipal AuthPrincipal p) {
        return ApiResponse.ok(historyRepo.findTop50ByUserIdOrderByCreatedAtDesc(p.userId()));
    }

    @GetMapping("/sessions")
    public ApiResponse<List<java.util.Map<String, Object>>> sessions(@AuthenticationPrincipal AuthPrincipal p) {
        List<java.util.Map<String, Object>> safe = sessionRepo.findByUserIdOrderByCreatedAtDesc(p.userId()).stream().map(s -> {
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("id", s.getId());
            row.put("deviceType", s.getDeviceType());
            row.put("userAgent", s.getUserAgent());
            row.put("ipAddress", s.getIpAddress());
            row.put("revoked", s.isRevoked());
            row.put("expiresAt", s.getExpiresAt());
            row.put("lastSeenAt", s.getLastSeenAt());
            row.put("createdAt", s.getCreatedAt());
            row.put("current", s.getId().equals(p.sessionId()));
            return row;
        }).toList();
        return ApiResponse.ok(safe);
    }

    @PostMapping("/sessions/logout-others")
    @Transactional
    public ApiResponse<Void> logoutOthers(@AuthenticationPrincipal AuthPrincipal p, HttpServletRequest req) {
        sessionRepo.findByUserIdOrderByCreatedAtDesc(p.userId()).forEach(s -> {
            if (!s.getId().equals(p.sessionId())) {
                s.setRevoked(true);
                sessionRepo.save(s);
            }
        });
        audit.record(p.userId(), p.email(), "LOGOUT_OTHER_DEVICES", "SESSION", String.valueOf(p.sessionId()), req.getRemoteAddr(), "Revoked all other active sessions");
        return ApiResponse.ok("Other sessions revoked.", null);
    }

    @GetMapping("/trusted-devices")
    public ApiResponse<List<TrustedDevice>> trustedDevices(@AuthenticationPrincipal AuthPrincipal p) {
        return ApiResponse.ok(deviceRepo.findByUserIdOrderByLastUsedAtDesc(p.userId()));
    }

    @DeleteMapping("/trusted-devices/{id}")
    @Transactional
    public ApiResponse<Void> revokeDevice(@AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id) {
        TrustedDevice d = deviceRepo.findById(id).orElseThrow(() -> ApiException.notFound("Device not found."));
        if (!d.getUserId().equals(p.userId())) throw ApiException.forbidden("Access denied.");
        deviceRepo.delete(d);
        return ApiResponse.ok("Device removed.", null);
    }
}
