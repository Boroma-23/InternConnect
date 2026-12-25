package com.internconnect.auth;

import com.internconnect.common.ApiException;
import com.internconnect.common.ApiResponse;
import com.internconnect.common.AuditService;
import com.internconnect.common.ClientIpResolver;
import com.internconnect.common.CryptoUtil;
import com.internconnect.config.AppProperties;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import com.internconnect.config.JwtService;
import com.internconnect.notification.NotificationService;
import com.internconnect.profile.*;
import com.internconnect.subscription.Subscription;
import com.internconnect.subscription.SubscriptionPlanRepository;
import com.internconnect.subscription.SubscriptionRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.security.SecureRandom;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserRepository userRepo;
    private final StudentProfileRepository studentRepo;
    private final RecruiterProfileRepository recruiterRepo;
    private final CompanyRepository companyRepo;
    private final SessionRepository sessionRepo;
    private final TrustedDeviceRepository trustedDeviceRepo;
    private final LoginHistoryRepository historyRepo;
    private final SubscriptionPlanRepository planRepo;
    private final SubscriptionRepository subRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final AuditService audit;
    private final NotificationService notifications;
    private final AppProperties props;

    public AuthController(UserRepository userRepo, StudentProfileRepository studentRepo,
                          RecruiterProfileRepository recruiterRepo, CompanyRepository companyRepo,
                          SessionRepository sessionRepo, TrustedDeviceRepository trustedDeviceRepo, LoginHistoryRepository historyRepo,
                          SubscriptionPlanRepository planRepo, SubscriptionRepository subRepo,
                          PasswordEncoder passwordEncoder, JwtService jwtService, OtpService otpService,
                          AuditService audit, NotificationService notifications, AppProperties props) {
        this.userRepo = userRepo;
        this.studentRepo = studentRepo;
        this.recruiterRepo = recruiterRepo;
        this.companyRepo = companyRepo;
        this.sessionRepo = sessionRepo;
        this.trustedDeviceRepo = trustedDeviceRepo;
        this.historyRepo = historyRepo;
        this.planRepo = planRepo;
        this.subRepo = subRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.audit = audit;
        this.notifications = notifications;
        this.props = props;
    }

    public record RegisterReq(
            @NotBlank String role,
            @NotBlank @Size(min = 2, max = 120) String fullName,
            @NotBlank @Email String email,
            String phone,
            @NotBlank @Size(min = 8, max = 100) String password,
            String companyName
    ) {}

    public record LoginReq(@NotBlank @Email String email, @NotBlank String password) {}
    public record VerifyOtpLoginReq(@NotBlank String challengeId, @NotBlank String otp) {}
    public record RefreshReq(@NotBlank String refreshToken) {}
    public record RecoveryRequest(@NotBlank String identifier) {}
    public record RecoveryReset(@NotBlank String identifier, @NotBlank String otp) {}
    public record ChangePasswordReq(@NotBlank String currentPassword, @NotBlank @Size(min = 8, max = 100) String newPassword) {}

    @PostMapping("/register")
    @Transactional
    public ApiResponse<Map<String, Object>> register(@Valid @RequestBody RegisterReq req, HttpServletRequest http) {
        String email = req.email().trim().toLowerCase();
        if (userRepo.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists.");
        }
        if (req.phone() != null && !req.phone().isBlank() && userRepo.existsByPhone(req.phone().trim())) {
            throw ApiException.conflict("An account with this phone number already exists.");
        }
        User.Role role;
        try {
            role = User.Role.valueOf(req.role().trim().toUpperCase());
        } catch (Exception e) {
            throw ApiException.badRequest("Invalid account role.");
        }
        if (role == User.Role.ADMIN) {
            throw ApiException.forbidden("Admin accounts cannot be self-registered.");
        }
        if (!req.password().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            throw ApiException.badRequest("Password must contain uppercase, lowercase, and numeric characters (min 8 chars).");
        }

        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(req.phone() == null || req.phone().isBlank() ? null : req.phone().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(role);
        user = userRepo.save(user);

        if (role == User.Role.STUDENT) {
            StudentProfile sp = new StudentProfile();
            sp.setUserId(user.getId());
            studentRepo.save(sp);
            final Long uid = user.getId();
            planRepo.findByCodeIgnoreCase("FREE").ifPresent(free -> {
                Subscription s = new Subscription();
                s.setUserId(uid);
                s.setPlanId(free.getId());
                s.setStatus("ACTIVE");
                s.setStartsAt(Instant.now());
                subRepo.save(s);
            });
        } else {
            if (req.companyName() == null || req.companyName().isBlank()) {
                throw ApiException.badRequest("Company name is required for recruiter registration.");
            }
            Company c = new Company();
            c.setName(req.companyName().trim());
            c = companyRepo.save(c);
            RecruiterProfile rp = new RecruiterProfile();
            rp.setUserId(user.getId());
            rp.setCompanyId(c.getId());
            recruiterRepo.save(rp);
        }

        notifications.notifyAndEmail(user.getId(), user.getEmail(), "SECURITY", "Welcome to InternConnect",
                "Your " + role.name().toLowerCase() + " account has been created successfully.");
        audit.record(user.getId(), user.getEmail(), "USER_REGISTERED", "USER", String.valueOf(user.getId()),
                ClientIpResolver.resolve(http, props), "Role=" + role);

        return ApiResponse.ok("Account created.", issueSession(user, http));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginReq req, HttpServletRequest http) {
        String email = req.email().trim().toLowerCase();
        String ua = http.getHeader("User-Agent") == null ? "" : http.getHeader("User-Agent");
        String ip = ClientIpResolver.resolve(http, props);
        boolean isMobile = isMobileAgent(ua);
        String browser = detectBrowser(ua);

        User user = userRepo.findByEmailIgnoreCase(email).orElse(null);
        if (user == null || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            logLogin(user != null ? user.getId() : null, email, ip, isMobile ? "MOBILE" : "DESKTOP", browser, ua, false, true, "Invalid credentials");
            throw ApiException.unauthorized("Invalid email or password.");
        }
        if (user.isSuspended()) {
            logLogin(user.getId(), email, ip, isMobile ? "MOBILE" : "DESKTOP", browser, ua, false, false, "Suspended account");
            throw ApiException.forbidden("Your account is suspended. Please contact support.");
        }

        // Enforce mobile login window (10:00 AM - 1:00 PM Asia/Kolkata) strictly on server
        if (isMobile && props.getSecurity().isMobileWindowEnforced()) {
            ZonedDateTime ist = ZonedDateTime.now(ZoneId.of(props.getSecurity().getMobileWindowZone()));
            int hour = ist.getHour();
            if (hour < props.getSecurity().getMobileWindowStartHour() || hour >= props.getSecurity().getMobileWindowEndHour()) {
                logLogin(user.getId(), email, ip, "MOBILE", browser, ua, false, false, "Outside 10 AM–1 PM IST mobile window");
                throw ApiException.forbidden("Mobile login is only permitted between 10:00 AM and 1:00 PM IST.");
            }
        }

        // Trusted-device fingerprints are one-way hashed before lookup; unknown Chrome devices require OTP.
        String fingerprint = http.getHeader("X-Device-Fingerprint");
        boolean trustedDevice = fingerprint != null && fingerprint.length() >= 24 && fingerprint.length() <= 128
                && trustedDeviceRepo.findByUserIdAndDeviceFingerprint(user.getId(), CryptoUtil.sha256Hex(fingerprint)).isPresent();
        if (trustedDevice) {
            trustedDeviceRepo.findByUserIdAndDeviceFingerprint(user.getId(), CryptoUtil.sha256Hex(fingerprint))
                    .ifPresent(d -> { d.setLastUsedAt(Instant.now()); trustedDeviceRepo.save(d); });
        }

        // Chrome login signal -> email OTP challenge unless this browser was explicitly trusted.
        if ("Chrome".equals(browser) && props.getSecurity().isChromeOtpEnabled() && !trustedDevice) {
            OtpVerification ov = otpService.issueOtp(user.getId(), user.getEmail(), "CHROME_LOGIN", false, "InternConnect Chrome Login Verification");
            audit.record(user.getId(), user.getEmail(), "CHROME_OTP_ISSUED", "USER", String.valueOf(user.getId()), ip, "User-Agent signal triggered OTP");
            Map<String, Object> challenge = new LinkedHashMap<>();
            challenge.put("otpRequired", true);
            challenge.put("challengeId", ov.getChallengeId());
            challenge.put("message", "Email OTP verification is required to complete this Chrome sign-in.");
            return ApiResponse.ok("OTP verification required.", challenge);
        }

        logLogin(user.getId(), email, ip, isMobile ? "MOBILE" : "DESKTOP", browser, ua, true, false, null);
        return ApiResponse.ok("Signed in.", issueSession(user, http));
    }

    @PostMapping("/login/verify-otp")
    @Transactional
    public ApiResponse<Map<String, Object>> verifyOtpLogin(@Valid @RequestBody VerifyOtpLoginReq req, HttpServletRequest http) {
        OtpVerification ov = otpService.verifyByChallenge(req.challengeId(), req.otp());
        if (!"CHROME_LOGIN".equals(ov.getPurpose())) {
            throw ApiException.badRequest("Invalid verification challenge purpose.");
        }
        User user = userRepo.findById(ov.getUserId()).orElseThrow(() -> ApiException.unauthorized("User not found."));
        if (user.isSuspended()) throw ApiException.forbidden("Your account is suspended. Please contact support.");
        String ua = http.getHeader("User-Agent") == null ? "" : http.getHeader("User-Agent");
        logLogin(user.getId(), user.getEmail(), ClientIpResolver.resolve(http, props), isMobileAgent(ua) ? "MOBILE" : "DESKTOP", detectBrowser(ua), ua, true, false, "Verified via email OTP");
        String fingerprint = normalizedFingerprint(http.getHeader("X-Device-Fingerprint"));
        if (fingerprint != null) {
            String hash = CryptoUtil.sha256Hex(fingerprint);
            TrustedDevice device = trustedDeviceRepo.findByUserIdAndDeviceFingerprint(user.getId(), hash)
                    .orElseGet(TrustedDevice::new);
            device.setUserId(user.getId());
            device.setDeviceFingerprint(hash);
            device.setDeviceName(detectBrowser(ua) + " browser");
            device.setLastUsedAt(Instant.now());
            trustedDeviceRepo.save(device);
            audit.record(user.getId(), user.getEmail(), "TRUSTED_DEVICE_REGISTERED", "USER",
                    String.valueOf(user.getId()), ClientIpResolver.resolve(http, props),
                    "Browser registered after successful email OTP");
        }
        audit.record(user.getId(), user.getEmail(), "CHROME_OTP_VERIFIED", "USER", String.valueOf(user.getId()), ClientIpResolver.resolve(http, props), "Login completed");
        return ApiResponse.ok("Signed in.", issueSession(user, http));
    }

    @PostMapping("/refresh")
    @Transactional
    public ApiResponse<Map<String, Object>> refresh(@Valid @RequestBody RefreshReq req, HttpServletRequest http) {
        String hash = CryptoUtil.sha256Hex(req.refreshToken());
        Session old = sessionRepo.findLockedByRefreshTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token."));
        if (old.isRevoked() || !Instant.now().isBefore(old.getExpiresAt())) {
            throw ApiException.unauthorized("Refresh token expired or revoked.");
        }
        User user = userRepo.findById(old.getUserId()).orElseThrow(() -> ApiException.unauthorized("Account unavailable."));
        if (user.isSuspended()) throw ApiException.forbidden("Account suspended.");

        // Rotate refresh token
        String newRefresh = CryptoUtil.generateSecureToken(48);
        old.setRefreshTokenHash(CryptoUtil.sha256Hex(newRefresh));
        old.setLastSeenAt(Instant.now());
        old.setExpiresAt(Instant.now().plus(props.getJwt().getRefreshTtlDays(), ChronoUnit.DAYS));
        sessionRepo.save(old);

        String accessToken = jwtService.createAccessToken(user, old.getId());
        return ApiResponse.ok(buildAuthPayload(user, accessToken, newRefresh));
    }

    @PostMapping("/logout")
    @Transactional
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                Long sid = jwtService.parse(authHeader.substring(7)).get("sid", Long.class);
                if (sid != null) {
                    sessionRepo.findById(sid).ifPresent(s -> { s.setRevoked(true); sessionRepo.save(s); });
                }
            } catch (Exception ignored) {}
        }
        return ApiResponse.ok("Logged out.", null);
    }

    @PostMapping("/recovery/request")
    @Transactional
    public ApiResponse<Void> requestRecovery(@Valid @RequestBody RecoveryRequest req, HttpServletRequest http) {
        String id = req.identifier().trim();
        User user = id.contains("@")
                ? userRepo.findByEmailIgnoreCase(id).orElse(null)
                : userRepo.findByPhone(id).orElse(null);

        // Non-enumerating response: do not reveal whether account exists or whether its cooldown is active.
        if (user != null) {
            try {
                otpService.issueOtp(user.getId(), user.getEmail(), "PASSWORD_RECOVERY", true, "InternConnect Password Recovery Code");
                audit.record(user.getId(), user.getEmail(), "RECOVERY_REQUESTED", "USER", String.valueOf(user.getId()),
                        ClientIpResolver.resolve(http, props), "Recovery OTP issued; 24h cooldown enforced");
            } catch (ApiException suppressed) {
                audit.record(user.getId(), user.getEmail(), "RECOVERY_REQUEST_SUPPRESSED", "USER",
                        String.valueOf(user.getId()), ClientIpResolver.resolve(http, props),
                        "Recovery request not issued; reason=" + suppressed.getErrorCode());
            }
        }
        return ApiResponse.ok("If an eligible account exists and recovery is available, instructions will be sent to its registered email.", null);
    }

    @PostMapping("/recovery/reset")
    @Transactional
    public ApiResponse<Void> resetPassword(@Valid @RequestBody RecoveryReset req, HttpServletRequest http) {
        String id = req.identifier().trim();
        User user = id.contains("@")
                ? userRepo.findByEmailIgnoreCase(id).orElse(null)
                : userRepo.findByPhone(id).orElse(null);
        if (user == null) throw ApiException.badRequest("Recovery request invalid.");
        OtpVerification ov = otpService.verifyLatest(user.getEmail(), "PASSWORD_RECOVERY", req.otp());
        if (!ov.getUserId().equals(user.getId())) throw ApiException.badRequest("Recovery request invalid.");
        String temporaryPassword = generateTemporaryPassword(16);
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setMustChangePassword(true);
        userRepo.save(user);
        sessionRepo.findByUserIdOrderByCreatedAtDesc(user.getId()).forEach(s -> { s.setRevoked(true); sessionRepo.save(s); });
        notifications.notifyAndEmail(user.getId(), user.getEmail(), "SECURITY", "Your temporary InternConnect password",
                "Your password was reset. Temporary password: " + temporaryPassword
                        + "\nSign in and change this password immediately. All previous sessions have been revoked.");
        audit.record(user.getId(), user.getEmail(), "PASSWORD_RESET", "USER", String.valueOf(user.getId()),
                ClientIpResolver.resolve(http, props), "Temporary password issued; change required at next sign-in");
        return ApiResponse.ok("If the recovery code was valid, a temporary password has been sent to your registered email.", null);
    }

    @PostMapping("/password/change")
    @Transactional
    public ApiResponse<Void> changePassword(@AuthenticationPrincipal AuthPrincipal principal,
                                            @Valid @RequestBody ChangePasswordReq req,
                                            HttpServletRequest http) {
        User user = userRepo.findById(principal.userId())
                .orElseThrow(() -> ApiException.unauthorized("Account unavailable."));
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Current password is incorrect.");
        }
        if (!req.newPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            throw ApiException.badRequest("Password must contain uppercase, lowercase, and numeric characters (min 8 chars).");
        }
        if (passwordEncoder.matches(req.newPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("Choose a password different from your current password.");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setMustChangePassword(false);
        userRepo.save(user);
        audit.record(user.getId(), user.getEmail(), "PASSWORD_CHANGED", "USER", String.valueOf(user.getId()),
                ClientIpResolver.resolve(http, props), "Password changed after authenticated verification");
        return ApiResponse.ok("Password changed successfully.", null);
    }

    private static final SecureRandom PASSWORD_RANDOM = new SecureRandom();
    private static final char[] PASSWORD_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();

    private String generateTemporaryPassword(int length) {
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) value.append(PASSWORD_ALPHABET[PASSWORD_RANDOM.nextInt(PASSWORD_ALPHABET.length)]);
        return value.toString();
    }

    private Map<String, Object> issueSession(User user, HttpServletRequest http) {
        String ua = http.getHeader("User-Agent") == null ? "" : http.getHeader("User-Agent");
        String refresh = CryptoUtil.generateSecureToken(48);
        Session s = new Session();
        s.setUserId(user.getId());
        s.setRefreshTokenHash(CryptoUtil.sha256Hex(refresh));
        s.setDeviceType(isMobileAgent(ua) ? "MOBILE" : "DESKTOP");
        s.setUserAgent(ua.length() > 490 ? ua.substring(0, 490) : ua);
        s.setIpAddress(ClientIpResolver.resolve(http, props));
        s.setExpiresAt(Instant.now().plus(props.getJwt().getRefreshTtlDays(), ChronoUnit.DAYS));
        s = sessionRepo.save(s);
        String access = jwtService.createAccessToken(user, s.getId());
        return buildAuthPayload(user, access, refresh);
    }

    private Map<String, Object> buildAuthPayload(User user, String access, String refresh) {
        Map<String, Object> u = new LinkedHashMap<>();
        u.put("id", user.getId());
        u.put("fullName", user.getFullName());
        u.put("email", user.getEmail());
        u.put("role", user.getRole().name());
        u.put("preferredLanguage", user.getPreferredLanguage());
        u.put("frenchVerified", user.isFrenchVerified());
        u.put("emailVerified", user.isEmailVerified());
        u.put("mustChangePassword", user.isMustChangePassword());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("accessToken", access);
        out.put("refreshToken", refresh);
        out.put("user", u);
        return out;
    }

    private void logLogin(Long uid, String email, String ip, String dev, String browser, String ua, boolean ok, boolean susp, String reason) {
        LoginHistory h = new LoginHistory();
        h.setUserId(uid);
        h.setEmailAttempted(email);
        h.setIpAddress(ip);
        h.setDeviceType(dev);
        h.setBrowser(browser);
        h.setUserAgent(ua.length() > 490 ? ua.substring(0, 490) : ua);
        h.setSuccess(ok);
        h.setSuspicious(susp);
        h.setReason(reason);
        historyRepo.save(h);
    }

    private static String normalizedFingerprint(String value) {
        if (value == null) return null;
        String normalized = value.trim();
        return normalized.matches("[A-Za-z0-9_-]{20,128}") ? normalized : null;
    }

    static boolean isMobileAgent(String ua) {
        String l = ua.toLowerCase();
        return l.contains("android") || l.contains("iphone") || l.contains("ipad") || l.contains("mobile");
    }

    static String detectBrowser(String ua) {
        String l = ua.toLowerCase();
        if (l.contains("edg/")) return "Edge";
        if (l.contains("opr/") || l.contains("opera")) return "Opera";
        if (l.contains("firefox/")) return "Firefox";
        if (l.contains("chrome/") || l.contains("crios/")) return "Chrome";
        if (l.contains("safari/")) return "Safari";
        return "Other";
    }
}
