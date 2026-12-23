package com.internconnect.common;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.internconnect.config.AppProperties;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("png", "jpg", "jpeg", "webp", "gif", "mp4", "webm", "pdf");
    private static final long MAX_BYTES = 10L * 1024L * 1024L;
    private final Path baseDir;
    private final Cloudinary cloudinary;
    private final boolean cloudEnabled;

    public FileStorageService(AppProperties props) {
        this.baseDir = Paths.get(props.getStorage().getUploadDir()).toAbsolutePath().normalize();
        this.cloudEnabled = props.getStorage().isCloudinaryConfigured();
        this.cloudinary = cloudEnabled ? new Cloudinary(ObjectUtils.asMap(
                "cloud_name", props.getStorage().getCloudName(),
                "api_key", props.getStorage().getApiKey(),
                "api_secret", props.getStorage().getApiSecret(),
                "secure", true)) : null;
    }

    public boolean isCloudEnabled() { return cloudEnabled; }

    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Uploaded file is empty.");
        if (file.getSize() > MAX_BYTES) throw ApiException.badRequest("File exceeds maximum allowed size of 10 MB.");
        if (folder == null || !folder.matches("[a-z0-9_-]+")) throw ApiException.badRequest("Invalid upload folder.");

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename());
        int dot = original.lastIndexOf('.');
        String ext = dot >= 0 ? original.substring(dot + 1).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) throw ApiException.badRequest("Unsupported file type: " + ext);

        String storedName = UUID.randomUUID() + "." + ext;
        String contentType = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        if (cloudEnabled) return storeInCloud(file, folder, storedName, ext, contentType);
        return storeLocally(file, folder, storedName, ext, contentType);
    }

    private StoredFile storeInCloud(MultipartFile file, String folder, String storedName, String ext, String contentType) {
        try {
            String resourceType = ext.equals("pdf") ? "raw" : (Set.of("mp4", "webm").contains(ext) ? "video" : "image");
            String publicId = "internconnect/" + folder + "/" + storedName.substring(0, storedName.lastIndexOf('.'))
                    + (resourceType.equals("raw") ? "." + ext : "");
            boolean privateAsset = folder.equals("resumes-private");
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "public_id", publicId,
                    "resource_type", resourceType,
                    "type", privateAsset ? "authenticated" : "upload",
                    "overwrite", false,
                    "use_filename", false));
            String url = privateAsset
                    ? "/api/v1/files/private/resumes/" + storedName
                    : String.valueOf(result.get("secure_url"));
            return new StoredFile(storedName, contentType, file.getSize(), url, ext);
        } catch (Exception e) {
            throw new IllegalStateException("Cloud media upload failed.", e);
        }
    }

    private StoredFile storeLocally(MultipartFile file, String folder, String storedName, String ext, String contentType) {
        try {
            Path targetDir = baseDir.resolve(folder).normalize();
            if (!targetDir.startsWith(baseDir)) throw ApiException.badRequest("Invalid upload path.");
            Files.createDirectories(targetDir);
            Path realBase = baseDir.toRealPath();
            Path realTargetDir = targetDir.toRealPath();
            if (!realTargetDir.startsWith(realBase)) throw ApiException.badRequest("Invalid upload directory.");
            Path target = realTargetDir.resolve(storedName).normalize();
            if (!target.startsWith(realTargetDir)) throw ApiException.badRequest("Invalid file destination.");
            file.transferTo(target);
            String url = folder.equals("resumes-private")
                    ? "/api/v1/files/private/resumes/" + storedName
                    : "/api/v1/files/" + folder + "/" + storedName;
            return new StoredFile(storedName, contentType, file.getSize(), url, ext);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store uploaded file", e);
        }
    }

    public String privateResumeUrl(String filename) {
        if (!cloudEnabled) throw ApiException.notFound("File not found.");
        String publicId = "internconnect/resumes-private/" + filename;
        return cloudinary.url().resourceType("raw").type("authenticated").secure(true)
                .signed(true).generate(publicId);
    }

    public Path resolve(String folder, String filename) {
        Path p = baseDir.resolve(folder).resolve(filename).normalize();
        if (!p.startsWith(baseDir) || !Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS)) throw ApiException.notFound("File not found.");
        try {
            Path realBase = baseDir.toRealPath();
            Path realFile = p.toRealPath();
            if (!realFile.startsWith(realBase) || !Files.isRegularFile(realFile, LinkOption.NOFOLLOW_LINKS)) throw ApiException.notFound("File not found.");
            return realFile;
        } catch (IOException e) {
            throw ApiException.notFound("File not found.");
        }
    }

    public record StoredFile(String fileName, String contentType, long sizeBytes, String url, String extension) {}
}
