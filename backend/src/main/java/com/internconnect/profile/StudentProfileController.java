package com.internconnect.profile;

import com.internconnect.auth.User;
import com.internconnect.auth.UserRepository;
import com.internconnect.common.ApiException;
import com.internconnect.common.ApiResponse;
import com.internconnect.common.FileStorageService;
import org.springframework.web.multipart.MultipartFile;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/students")
public class StudentProfileController {
    private final UserRepository userRepo;
    private final StudentProfileRepository profileRepo;
    private final FileStorageService storage;

    public StudentProfileController(UserRepository userRepo, StudentProfileRepository profileRepo, FileStorageService storage) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
        this.storage = storage;
    }

    public record ProfileReq(
            String fullName, String phone, String avatarUrl, String location,
            String college, String degree, Integer graduationYear, String bio,
            String skills, String projects, String certifications, String achievements,
            String workExperience, String portfolioUrl, String resumeUrl
    ) {}

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<Map<String, Object>> getProfile(@AuthenticationPrincipal AuthPrincipal p) {
        User u = userRepo.findById(p.userId()).orElseThrow();
        StudentProfile sp = profileRepo.findById(p.userId()).orElseGet(() -> {
            StudentProfile np = new StudentProfile();
            np.setUserId(p.userId());
            return profileRepo.save(np);
        });
        return ApiResponse.ok(toMap(u, sp));
    }

    @PostMapping(value = "/profile/resume", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ApiResponse<Map<String, Object>> uploadResume(@AuthenticationPrincipal AuthPrincipal p,
                                                          @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Choose a PDF resume to upload.");
        if (file.getSize() > 10L * 1024 * 1024) throw ApiException.badRequest("Resume must be 10 MB or smaller.");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(java.util.Locale.ROOT);
        if (!original.endsWith(".pdf") || (file.getContentType() != null
                && !file.getContentType().equalsIgnoreCase("application/pdf")
                && !file.getContentType().equalsIgnoreCase("application/octet-stream"))) {
            throw ApiException.badRequest("Resume upload must be a PDF file.");
        }
        try (java.io.InputStream input = file.getInputStream()) {
            byte[] signature = input.readNBytes(5);
            if (!java.util.Arrays.equals(signature, new byte[]{'%', 'P', 'D', 'F', '-'})) {
                throw ApiException.badRequest("The uploaded file does not contain a valid PDF signature.");
            }
        } catch (java.io.IOException ex) {
            throw ApiException.badRequest("Unable to read the uploaded resume.");
        }
        FileStorageService.StoredFile stored = storage.store(file, "resumes-private");
        StudentProfile profile = profileRepo.findById(p.userId()).orElseGet(() -> {
            StudentProfile created = new StudentProfile();
            created.setUserId(p.userId());
            return created;
        });
        String url = "/api/v1/files/private/resumes/" + stored.fileName();
        profile.setResumeUrl(url);
        profileRepo.save(profile);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resumeUrl", url);
        result.put("fileName", stored.fileName());
        result.put("sizeBytes", stored.sizeBytes());
        return ApiResponse.ok("Resume uploaded securely.", result);
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    @Transactional
    public ApiResponse<Map<String, Object>> updateProfile(@AuthenticationPrincipal AuthPrincipal p, @RequestBody ProfileReq req) {
        validateLink(req.avatarUrl(), "avatarUrl");
        validateLink(req.portfolioUrl(), "portfolioUrl");
        validateLink(req.resumeUrl(), "resumeUrl");
        User u = userRepo.findById(p.userId()).orElseThrow();
        if (req.fullName() != null && !req.fullName().isBlank()) u.setFullName(req.fullName().trim());
        if (req.phone() != null) u.setPhone(req.phone().isBlank() ? null : req.phone().trim());
        userRepo.save(u);

        StudentProfile sp = profileRepo.findById(p.userId()).orElseGet(() -> {
            StudentProfile np = new StudentProfile();
            np.setUserId(p.userId());
            return np;
        });
        sp.setAvatarUrl(req.avatarUrl());
        sp.setLocation(req.location());
        sp.setCollege(req.college());
        sp.setDegree(req.degree());
        sp.setGraduationYear(req.graduationYear());
        sp.setBio(req.bio());
        sp.setSkills(req.skills());
        sp.setProjects(req.projects());
        sp.setCertifications(req.certifications());
        sp.setAchievements(req.achievements());
        sp.setWorkExperience(req.workExperience());
        sp.setPortfolioUrl(req.portfolioUrl());
        sp.setResumeUrl(req.resumeUrl());
        sp = profileRepo.save(sp);
        return ApiResponse.ok("Profile updated.", toMap(u, sp));
    }

    private void validateLink(String value, String field) {
        if (value == null || value.isBlank()) return;
        String v = value.trim();
        if (v.length() > 500 || v.startsWith("//") || v.contains("\\")
                || v.chars().anyMatch(ch -> ch < 0x20 || ch == 0x7f)) {
            throw ApiException.badRequest("Invalid " + field + ".");
        }
        if (v.startsWith("/")) {
            if (!v.matches("/api/v1/files/(posts|public-space|avatars|companies)/[A-Za-z0-9._-]+") && !v.matches("/api/v1/files/private/resumes/[A-Za-z0-9-]+\\.pdf")) throw ApiException.badRequest("Invalid " + field + ".");
            return;
        }
        try {
            java.net.URI uri = java.net.URI.create(v);
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null) {
                throw ApiException.badRequest("Only HTTP(S) links are allowed for " + field + ".");
            }
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Invalid " + field + ".");
        }
    }

    private Map<String, Object> toMap(User u, StudentProfile sp) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("userId", u.getId());
        m.put("fullName", u.getFullName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("avatarUrl", sp.getAvatarUrl());
        m.put("location", sp.getLocation());
        m.put("college", sp.getCollege());
        m.put("degree", sp.getDegree());
        m.put("graduationYear", sp.getGraduationYear());
        m.put("bio", sp.getBio());
        m.put("skills", sp.getSkills());
        m.put("projects", sp.getProjects());
        m.put("certifications", sp.getCertifications());
        m.put("achievements", sp.getAchievements());
        m.put("workExperience", sp.getWorkExperience());
        m.put("portfolioUrl", sp.getPortfolioUrl());
        m.put("resumeUrl", sp.getResumeUrl());
        m.put("profileCompletion", sp.completionPercent(u.getFullName(), u.getPhone()));
        return m;
    }
}
