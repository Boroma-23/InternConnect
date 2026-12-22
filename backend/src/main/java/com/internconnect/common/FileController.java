package com.internconnect.common;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    // Only media intended for public rendering may be served from this unauthenticated
    // endpoint. Resume/document folders are deliberately excluded until they have an
    // owner-bound download endpoint.
    private static final Set<String> PUBLIC_FOLDERS = Set.of("posts", "public-space", "avatars", "companies");

    private final FileStorageService storage;
    public FileController(FileStorageService storage) { this.storage = storage; }

    @GetMapping("/{folder}/{filename:.+}")
    public ResponseEntity<Resource> serve(@PathVariable String folder, @PathVariable String filename) throws Exception {
        if (!folder.matches("[a-z0-9_-]+") || filename.contains("..")) {
            throw ApiException.badRequest("Invalid file path.");
        }
        if (!PUBLIC_FOLDERS.contains(folder)) {
            throw ApiException.notFound("File not found.");
        }
        Path path = storage.resolve(folder, filename);
        String contentType = Files.probeContentType(path);
        Resource res = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.APPLICATION_OCTET_STREAM)
                .header("X-Content-Type-Options", "nosniff")
                .header("Cache-Control", "public, max-age=3600")
                .body(res);
    }
}
