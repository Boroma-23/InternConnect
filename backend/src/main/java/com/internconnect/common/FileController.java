package com.internconnect.common;

import com.internconnect.application.Application;
import com.internconnect.application.ApplicationRepository;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import com.internconnect.internship.Internship;
import com.internconnect.internship.InternshipRepository;
import com.internconnect.profile.StudentProfile;
import com.internconnect.profile.StudentProfileRepository;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    private static final Set<String> PUBLIC_FOLDERS = Set.of("posts", "public-space", "avatars", "companies");
    private final FileStorageService storage;
    private final StudentProfileRepository profiles;
    private final ApplicationRepository applications;
    private final InternshipRepository internships;

    public FileController(FileStorageService storage, StudentProfileRepository profiles,
                          ApplicationRepository applications, InternshipRepository internships) {
        this.storage = storage;
        this.profiles = profiles;
        this.applications = applications;
        this.internships = internships;
    }

    @GetMapping("/{folder}/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String folder, @PathVariable String filename) throws Exception {
        if (!folder.matches("[a-z0-9_-]+") || filename.contains("..")) {
            throw ApiException.badRequest("Invalid file path.");
        }
        if (!PUBLIC_FOLDERS.contains(folder)) throw ApiException.notFound("File not found.");
        return resource(storage.resolve(folder, filename), true, filename);
    }

    @GetMapping("/private/resumes/{filename:.+}")
    @PreAuthorize("hasAnyRole('STUDENT','RECRUITER','ADMIN')")
    public ResponseEntity<?> privateResume(@AuthenticationPrincipal AuthPrincipal principal,
                                                   @PathVariable String filename) throws Exception {
        if (filename.contains("..") || !filename.matches("[A-Za-z0-9-]+\\.pdf")) {
            throw ApiException.notFound("File not found.");
        }
        String url = "/api/v1/files/private/resumes/" + filename;
        boolean allowed = principal.role().name().equals("ADMIN");
        if (principal.role().name().equals("STUDENT")) {
            allowed = profiles.findById(principal.userId()).map(StudentProfile::getResumeUrl)
                    .filter(url::equals).isPresent();
        } else if (principal.role().name().equals("RECRUITER")) {
            allowed = applications.findForRecruiter(principal.userId()).stream()
                    .anyMatch(a -> url.equals(a.getResumeSnapshotUrl()));
        }
        if (!allowed) throw ApiException.notFound("File not found.");
        if (storage.isCloudEnabled()) {
            return ResponseEntity.status(302).location(URI.create(storage.privateResumeUrl(filename)))
                    .header("Cache-Control", "private, no-store").build();
        }
        return resource(storage.resolve("resumes-private", filename), false, filename);
    }

    private ResponseEntity<Resource> resource(Path path, boolean isPublic, String filename) throws Exception {
        String contentType = Files.probeContentType(path);
        return ResponseEntity.ok()
                .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM)
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header("Cache-Control", isPublic ? "public, max-age=3600" : "private, no-store")
                .body(new UrlResource(path.toUri()));
    }
}
