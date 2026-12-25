package com.internconnect.publicspace;

import com.internconnect.auth.User;
import com.internconnect.auth.UserRepository;
import com.internconnect.common.ApiException;
import com.internconnect.common.ApiResponse;
import com.internconnect.common.FileStorageService;
import com.internconnect.common.PageResponse;
import com.internconnect.config.JwtAuthFilter.AuthPrincipal;
import com.internconnect.notification.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/public-space")
public class PublicSpaceController {
    private final PostRepository postRepo;
    private final PostMediaRepository mediaRepo;
    private final CommentRepository commentRepo;
    private final LikeRepository likeRepo;
    private final ConnectionRepository connRepo;
    private final AppSettingRepository settingRepo;
    private final UserRepository userRepo;
    private final FileStorageService storage;
    private final NotificationService notifications;
    private final JdbcTemplate jdbc;

    public PublicSpaceController(PostRepository postRepo, PostMediaRepository mediaRepo,
                                 CommentRepository commentRepo, LikeRepository likeRepo,
                                 ConnectionRepository connRepo, AppSettingRepository settingRepo,
                                 UserRepository userRepo, FileStorageService storage,
                                 NotificationService notifications, JdbcTemplate jdbc) {
        this.postRepo = postRepo;
        this.mediaRepo = mediaRepo;
        this.commentRepo = commentRepo;
        this.likeRepo = likeRepo;
        this.connRepo = connRepo;
        this.settingRepo = settingRepo;
        this.userRepo = userRepo;
        this.storage = storage;
        this.notifications = notifications;
        this.jdbc = jdbc;
    }

    public record PostReq(@NotBlank @Size(max = 5000) String content, String visibility) {}
    public record CommentReq(@NotBlank @Size(max = 2000) String content, Long parentCommentId) {}

    @GetMapping("/mentions")
    public ApiResponse<List<Map<String, Object>>> mentionCandidates(
            @AuthenticationPrincipal AuthPrincipal p,
            @RequestParam(defaultValue = "") String q) {
        String term = q == null ? "" : q.trim();
        if (term.length() < 2 || term.length() > 80) {
            throw ApiException.badRequest("Enter at least 2 and at most 80 characters to search students.");
        }
        List<Map<String, Object>> matches = userRepo.searchStudents(p.userId(), term).stream()
                .limit(10)
                .map(user -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", user.getId());
                    item.put("fullName", user.getFullName());
                    return item;
                }).toList();
        return ApiResponse.ok(matches);
    }

    @GetMapping("/hashtags/{tag}/posts")
    public ApiResponse<PageResponse<Map<String, Object>>> hashtagPosts(
            @AuthenticationPrincipal AuthPrincipal p,
            @PathVariable String tag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        String normalized = tag.startsWith("#") ? tag.substring(1) : tag;
        if (!normalized.matches("[A-Za-z0-9_]{1,50}")) {
            throw ApiException.badRequest("Hashtags must contain 1–50 letters, numbers, or underscores.");
        }
        PageRequest pr = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        Page<Post> pg;
        Long viewerId = p == null ? null : p.userId();
        if (p == null) {
            pg = postRepo.findPublicByHashtag(normalized, pr);
        } else if (p.role() == User.Role.ADMIN) {
            pg = postRepo.findAllByHashtag(normalized, pr);
        } else {
            Set<Long> visibleAuthorIds = connectedSet(viewerId);
            visibleAuthorIds.add(viewerId);
            pg = postRepo.findVisibleByHashtag(normalized, visibleAuthorIds, pr);
        }
        List<Map<String, Object>> dtos = pg.getContent().stream()
                .map(post -> toPostDto(post, viewerId)).toList();
        return ApiResponse.ok(new PageResponse<>(dtos, pg.getNumber(), pg.getSize(),
                pg.getTotalElements(), pg.getTotalPages(), pg.isLast()));
    }

    @GetMapping("/quota")
    public ApiResponse<Map<String, Object>> quota(@AuthenticationPrincipal AuthPrincipal p) {
        return ApiResponse.ok(computeQuota(p.userId()));
    }

    @GetMapping("/posts")
    public ApiResponse<PageResponse<Map<String, Object>>> feed(
            @AuthenticationPrincipal AuthPrincipal p,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PageRequest pr = PageRequest.of(Math.max(0, page), Math.min(50, Math.max(1, size)));
        Long viewerId = p != null ? p.userId() : null;
        Page<Post> pg;
        if (p == null) {
            pg = postRepo.findByDeletedFalseAndVisibilityOrderByCreatedAtDesc("PUBLIC", pr);
        } else if (p.role() == User.Role.ADMIN) {
            pg = postRepo.findByDeletedFalseOrderByCreatedAtDesc(pr);
        } else {
            Set<Long> visibleAuthorIds = connectedSet(viewerId);
            visibleAuthorIds.add(viewerId);
            pg = postRepo.findVisibleToAuthors(visibleAuthorIds, pr);
        }

        List<Map<String, Object>> dtos = pg.getContent().stream()
                .map(post -> toPostDto(post, viewerId))
                .toList();
        return ApiResponse.ok(new PageResponse<>(dtos, pg.getNumber(), pg.getSize(), pg.getTotalElements(), pg.getTotalPages(), pg.isLast()));
    }

    @GetMapping("/posts/{id}")
    public ApiResponse<Map<String, Object>> getPost(
            @AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!canViewPost(post, p)) throw ApiException.notFound("Post not found.");
        return ApiResponse.ok(toPostDto(post, p == null ? null : p.userId()));
    }

    @PostMapping(value = "/posts", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Transactional
    public ApiResponse<Map<String, Object>> createJson(@AuthenticationPrincipal AuthPrincipal p, @Valid @RequestBody PostReq req) {
        enforcePostingQuota(p.userId());
        Post post = savePost(p.userId(), req.content(), req.visibility());
        return ApiResponse.ok("Post published.", toPostDto(post, p.userId()));
    }

    @PostMapping(value = "/posts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Transactional
    public ApiResponse<Map<String, Object>> createWithMedia(@AuthenticationPrincipal AuthPrincipal p,
                                                            @RequestParam String content,
                                                            @RequestParam(defaultValue = "PUBLIC") String visibility,
                                                            @RequestParam(required = false) MultipartFile file) {
        if (content == null || content.isBlank()) throw ApiException.badRequest("Post content cannot be empty.");
        if (content.length() > 5000) throw ApiException.badRequest("Post content must be 5,000 characters or fewer.");
        enforcePostingQuota(p.userId());
        Post post = savePost(p.userId(), content, visibility);
        if (file != null && !file.isEmpty()) {
            FileStorageService.StoredFile sf = storage.store(file, "posts");
            PostMedia pm = new PostMedia();
            pm.setPostId(post.getId());
            pm.setMediaType(Set.of("mp4", "webm").contains(sf.extension()) ? "VIDEO" : "IMAGE");
            pm.setFileName(sf.fileName());
            pm.setContentType(sf.contentType());
            pm.setUrl(sf.url());
            pm.setSizeBytes(sf.sizeBytes());
            mediaRepo.save(pm);
        }
        return ApiResponse.ok("Post published.", toPostDto(post, p.userId()));
    }

    @PutMapping("/posts/{id}")
    @Transactional
    public ApiResponse<Map<String, Object>> editPost(@AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id, @Valid @RequestBody PostReq req) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!post.getAuthorId().equals(p.userId())) throw ApiException.forbidden("You can only edit your own posts.");
        if (post.getCreatedAt().isBefore(Instant.now().minusSeconds(30 * 60))) {
            throw ApiException.forbidden("Posts can only be edited within 30 minutes of publishing.");
        }
        post.setContent(req.content().trim());
        if (req.visibility() != null) post.setVisibility(cleanVisibility(req.visibility()));
        return ApiResponse.ok("Post updated.", toPostDto(postRepo.save(post), p.userId()));
    }

    @DeleteMapping("/posts/{id}")
    @Transactional
    public ApiResponse<Void> deletePost(@AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!post.getAuthorId().equals(p.userId()) && p.role() != User.Role.ADMIN) {
            throw ApiException.forbidden("Access denied.");
        }
        post.setDeleted(true);
        postRepo.save(post);
        return ApiResponse.ok("Post deleted.", null);
    }

    @PostMapping("/posts/{id}/like")
    @Transactional
    public ApiResponse<Map<String, Object>> toggleLike(@AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!canViewPost(post, p)) throw ApiException.notFound("Post not found.");
        var existing = likeRepo.findByPostIdAndUserId(id, p.userId());
        boolean liked;
        if (existing.isPresent()) {
            likeRepo.delete(existing.get());
            liked = false;
        } else {
            Like l = new Like();
            l.setPostId(id);
            l.setUserId(p.userId());
            likeRepo.save(l);
            liked = true;
            if (!post.getAuthorId().equals(p.userId())) {
                notifications.notify(post.getAuthorId(), "SOCIAL", "New Like", "Someone liked your Public Space post.");
            }
        }
        return ApiResponse.ok(Map.of("liked", liked, "likeCount", likeRepo.countByPostId(id)));
    }

    @GetMapping("/posts/{id}/comments")
    public ApiResponse<List<Map<String, Object>>> listComments(@PathVariable Long id,
                                                                  @AuthenticationPrincipal AuthPrincipal p) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!canViewPost(post, p)) throw ApiException.notFound("Post not found.");
        List<Map<String, Object>> list = commentRepo.findByPostIdAndDeletedFalseOrderByCreatedAtAsc(id).stream().map(c -> {
            User author = userRepo.findById(c.getAuthorId()).orElse(null);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("postId", c.getPostId());
            m.put("parentCommentId", c.getParentCommentId());
            m.put("authorId", c.getAuthorId());
            m.put("authorName", author != null ? author.getFullName() : "Member");
            m.put("content", displayMentions(c.getContent()));
            m.put("createdAt", c.getCreatedAt());
            return m;
        }).toList();
        return ApiResponse.ok(list);
    }

    @PostMapping("/posts/{id}/comments")
    @Transactional
    public ApiResponse<Comment> addComment(@AuthenticationPrincipal AuthPrincipal p, @PathVariable Long id, @Valid @RequestBody CommentReq req) {
        Post post = postRepo.findById(id).orElseThrow(() -> ApiException.notFound("Post not found."));
        if (!canViewPost(post, p) || post.isDeleted()) throw ApiException.notFound("Post not found.");
        if (req.parentCommentId() != null) {
            Comment parent = commentRepo.findById(req.parentCommentId())
                    .orElseThrow(() -> ApiException.badRequest("Parent comment not found."));
            if (!parent.getPostId().equals(id) || parent.isDeleted()) {
                throw ApiException.badRequest("Parent comment must belong to this post and be active.");
            }
        }
        Comment c = new Comment();
        c.setPostId(id);
        c.setAuthorId(p.userId());
        c.setParentCommentId(req.parentCommentId());
        c.setContent(req.content().trim());
        c = commentRepo.save(c);
        notifyMentionedStudents(post, req.content());
        if (!post.getAuthorId().equals(p.userId())) {
            notifications.notify(post.getAuthorId(), "SOCIAL", "New Comment", "Someone commented on your Public Space post.");
        }
        return ApiResponse.ok("Comment posted.", c);
    }

    private boolean canViewPost(Post post, AuthPrincipal viewer) {
        if (post.isDeleted()) return false;
        if ("PUBLIC".equals(post.getVisibility())) return true;
        return viewer != null && (post.getAuthorId().equals(viewer.userId())
                || viewer.role() == User.Role.ADMIN
                || connectedSet(viewer.userId()).contains(post.getAuthorId()));
    }

    private void enforcePostingQuota(Long userId) {
        // Serialize writes per user so parallel requests cannot both pass the daily quota check.
        userRepo.findLockedById(userId)
                .orElseThrow(() -> ApiException.unauthorized("Account unavailable."));
        Map<String, Object> q = computeQuota(userId);
        int limit = ((Number) q.get("dailyLimit")).intValue();
        long used = ((Number) q.get("postsToday")).longValue();
        if (limit >= 0 && used >= limit) {
            throw ApiException.forbidden("Daily posting limit reached (" + used + "/" + limit
                    + "). Connect with more students to increase your Public Space quota.");
        }
    }

    public Map<String, Object> computeQuota(Long userId) {
        long connections = connRepo.countForUser(userId);
        int t0Max = intSetting("public_space.tier0.max_connections", 0);
        int t0Lim = intSetting("public_space.tier0.daily_limit", 0);
        int t1Max = intSetting("public_space.tier1.max_connections", 1);
        int t1Lim = intSetting("public_space.tier1.daily_limit", 1);
        int t2Max = intSetting("public_space.tier2.max_connections", 5);
        int t2Lim = intSetting("public_space.tier2.daily_limit", 2);
        int t3Max = intSetting("public_space.tier3.max_connections", 10);
        int t3Lim = intSetting("public_space.tier3.daily_limit", 5);
        int t4Lim = intSetting("public_space.tier4.daily_limit", -1);

        int limit = connections <= t0Max ? t0Lim
                : connections <= t1Max ? t1Lim
                : connections <= t2Max ? t2Lim
                : connections <= t3Max ? t3Lim : t4Lim;
        ZoneId quotaZone = ZoneId.of("Asia/Kolkata");
        Instant dayStart = ZonedDateTime.now(quotaZone).toLocalDate().atStartOfDay(quotaZone).toInstant();
        long postsToday = postRepo.countByAuthorIdAndDeletedFalseAndCreatedAtAfter(userId, dayStart);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("connectionCount", connections);
        m.put("dailyLimit", limit);
        m.put("postsToday", postsToday);
        return m;
    }

    private int intSetting(String key, int fallback) {
        return settingRepo.findById(key).map(s -> {
            try { return Integer.parseInt(s.getSettingValue().trim()); }
            catch (Exception e) { return fallback; }
        }).orElse(fallback);
    }

    private Post savePost(Long authorId, String content, String visibility) {
        Post post = new Post();
        post.setAuthorId(authorId);
        post.setContent(content.trim());
        post.setVisibility(cleanVisibility(visibility));
        Post saved = postRepo.save(post);
        notifyMentionedStudents(saved, content);
        return saved;
    }

    // Mention tokens use @[studentId], inserted from the authenticated candidate lookup.
    private void notifyMentionedStudents(Post post, String content) {
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("@\\[(\\d{1,19})\\]").matcher(content);
        Set<Long> mentionedIds = new HashSet<>();
        while (matcher.find()) {
            try { mentionedIds.add(Long.parseLong(matcher.group(1))); }
            catch (NumberFormatException ignored) { /* Ignore malformed mention tokens. */ }
        }
        for (Long mentionedId : mentionedIds) {
            if (mentionedId.equals(post.getAuthorId())) continue;
            User mentioned = userRepo.findById(mentionedId).orElse(null);
            if (mentioned == null || mentioned.getRole() != User.Role.STUDENT || mentioned.isSuspended()) continue;
            if ("CONNECTIONS_ONLY".equals(post.getVisibility())
                    && !connectedSet(mentionedId).contains(post.getAuthorId())) continue;
            notifications.notify(mentionedId, "SOCIAL", "You were mentioned",
                    "You were mentioned in a Public Space post by another student.");
        }
    }

    private String displayMentions(String content) {
        if (content == null || content.isEmpty()) return content;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("@\\[(\\d{1,19})\\]").matcher(content);
        Set<Long> ids = new HashSet<>();
        while (matcher.find()) {
            try { ids.add(Long.parseLong(matcher.group(1))); }
            catch (NumberFormatException ignored) { /* Ignore malformed mention tokens. */ }
        }
        if (ids.isEmpty()) return content;
        Map<Long, String> names = new HashMap<>();
        userRepo.findAllById(ids).forEach(user -> {
            if (user.getRole() == User.Role.STUDENT && !user.isSuspended()) {
                names.put(user.getId(), user.getFullName());
            }
        });
        matcher = java.util.regex.Pattern.compile("@\\[(\\d{1,19})\\]").matcher(content);
        StringBuffer rendered = new StringBuffer();
        while (matcher.find()) {
            String replacement;
            try {
                Long id = Long.parseLong(matcher.group(1));
                replacement = "@" + names.getOrDefault(id, "Member");
            } catch (NumberFormatException ignored) {
                replacement = "@Member";
            }
            matcher.appendReplacement(rendered, java.util.regex.Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(rendered);
        return rendered.toString();
    }

    private String cleanVisibility(String v) {
        return "CONNECTIONS_ONLY".equalsIgnoreCase(v) ? "CONNECTIONS_ONLY" : "PUBLIC";
    }

    private Set<Long> connectedSet(Long userId) {
        Set<Long> set = new HashSet<>();
        for (Connection c : connRepo.findForUser(userId)) {
            set.add(c.getUserAId().equals(userId) ? c.getUserBId() : c.getUserAId());
        }
        return set;
    }

    private Map<String, Object> toPostDto(Post post, Long viewerId) {
        User author = userRepo.findById(post.getAuthorId()).orElse(null);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", post.getId());
        m.put("authorId", post.getAuthorId());
        m.put("authorName", author != null ? author.getFullName() : "Member");
        m.put("content", post.getContent());
        m.put("displayContent", displayMentions(post.getContent()));
        m.put("visibility", post.getVisibility());
        m.put("media", mediaRepo.findByPostId(post.getId()));
        m.put("likeCount", likeRepo.countByPostId(post.getId()));
        m.put("commentCount", commentRepo.countByPostIdAndDeletedFalse(post.getId()));
        m.put("likedByMe", viewerId != null && likeRepo.existsByPostIdAndUserId(post.getId(), viewerId));
        long saveCount = jdbc.queryForObject("SELECT COUNT(*) FROM post_saves WHERE post_id = ?", Long.class, post.getId());
        long shareCount = jdbc.queryForObject("SELECT COUNT(*) FROM post_shares WHERE post_id = ?", Long.class, post.getId());
        m.put("saveCount", saveCount);
        m.put("shareCount", shareCount);
        m.put("savedByMe", viewerId != null && Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM post_saves WHERE post_id = ? AND user_id = ?)",
                Boolean.class, post.getId(), viewerId)));
        m.put("createdAt", post.getCreatedAt());
        return m;
    }
}
