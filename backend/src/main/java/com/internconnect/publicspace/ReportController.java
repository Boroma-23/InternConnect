package com.internconnect.publicspace;

import com.internconnect.common.ApiResponse;
import com.internconnect.common.ApiException;
import com.internconnect.auth.UserRepository;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportRepository repo;
    private final PostRepository posts;
    private final UserRepository users;
    private final ConnectionRepository connections;
    public ReportController(ReportRepository repo, PostRepository posts, UserRepository users, ConnectionRepository connections) {
        this.repo = repo;
        this.posts = posts;
        this.users = users;
        this.connections = connections;
    }

    public record ReportReq(@NotBlank @Size(max = 24) String targetType, @NotNull Long targetId, @NotBlank @Size(max = 600) String reason) {}

    @PostMapping
    @Transactional
    public ApiResponse<Report> create(@AuthenticationPrincipal AuthPrincipal p, @Valid @RequestBody ReportReq req) {
        Report r = new Report();
        String targetType = req.targetType().trim().toUpperCase();
        String reason = req.reason().trim();
        if (reason.length() > 600) throw ApiException.badRequest("Report reason must be 600 characters or fewer.");
        if ("POST".equals(targetType)) {
            Post post = posts.findById(req.targetId()).orElseThrow(() -> ApiException.notFound("Post not found."));
            if (post.isDeleted()) throw ApiException.notFound("Post not found.");
            if (post.getAuthorId().equals(p.userId())) throw ApiException.badRequest("You cannot report your own post.");
            boolean visible = "PUBLIC".equals(post.getVisibility())
                    || connections.findByUserAIdAndUserBId(p.userId(), post.getAuthorId()).isPresent()
                    || connections.findByUserAIdAndUserBId(post.getAuthorId(), p.userId()).isPresent();
            if (!visible) throw ApiException.notFound("Post not found.");
        } else if ("USER".equals(targetType)) {
            if (!users.existsById(req.targetId())) throw ApiException.notFound("User not found.");
            if (req.targetId().equals(p.userId())) throw ApiException.badRequest("You cannot report yourself.");
        } else {
            throw ApiException.badRequest("Report targetType must be POST or USER.");
        }
        if (repo.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(p.userId(), targetType, req.targetId(), "OPEN")) {
            throw ApiException.conflict("You already have an open report for this target.");
        }
        r.setReporterId(p.userId());
        r.setTargetType(targetType);
        r.setTargetId(req.targetId());
        r.setReason(reason);
        return ApiResponse.ok("Report submitted for moderation.", repo.save(r));
    }
}
