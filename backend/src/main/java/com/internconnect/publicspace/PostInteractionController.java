package com.internconnect.publicspace;

import com.internconnect.common.ApiException;
import com.internconnect.common.ApiResponse;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/public-space/posts")
public class PostInteractionController {
    private final JdbcTemplate jdbc;

    public PostInteractionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostMapping("/{postId}/save")
    @Transactional
    public ApiResponse<Map<String, Object>> toggleSave(
            @AuthenticationPrincipal AuthPrincipal principal, @PathVariable long postId) {
        requireVisible(postId, principal.userId());
        Integer exists = jdbc.queryForObject(
                "SELECT COUNT(*) FROM post_saves WHERE post_id = ? AND user_id = ?",
                Integer.class, postId, principal.userId());
        boolean saved;
        if (exists != null && exists > 0) {
            jdbc.update("DELETE FROM post_saves WHERE post_id = ? AND user_id = ?", postId, principal.userId());
            saved = false;
        } else {
            jdbc.update("INSERT INTO post_saves(post_id, user_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                    postId, principal.userId());
            saved = true;
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("saved", saved);
        result.put("saveCount", jdbc.queryForObject(
                "SELECT COUNT(*) FROM post_saves WHERE post_id = ?", Long.class, postId));
        return ApiResponse.ok(result);
    }

    @PostMapping("/{postId}/share")
    @Transactional
    public ApiResponse<Map<String, Object>> recordShare(
            @AuthenticationPrincipal AuthPrincipal principal, @PathVariable long postId) {
        requireVisible(postId, principal.userId());
        jdbc.update("INSERT INTO post_shares(post_id, user_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                postId, principal.userId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("shared", true);
        result.put("shareCount", jdbc.queryForObject(
                "SELECT COUNT(*) FROM post_shares WHERE post_id = ?", Long.class, postId));
        return ApiResponse.ok("Share recorded.", result);
    }

    private void requireVisible(long postId, long viewerId) {
        Integer count = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM posts p
                WHERE p.id = ? AND p.deleted = FALSE
                  AND (p.visibility = 'PUBLIC' OR p.author_id = ?
                       OR EXISTS (
                           SELECT 1 FROM connections c
                           WHERE (c.user_a_id = ? AND c.user_b_id = p.author_id)
                              OR (c.user_b_id = ? AND c.user_a_id = p.author_id)
                       ))
                """, Integer.class, postId, viewerId, viewerId, viewerId);
        if (count == null || count == 0) throw ApiException.notFound("Post not found.");
    }
}
