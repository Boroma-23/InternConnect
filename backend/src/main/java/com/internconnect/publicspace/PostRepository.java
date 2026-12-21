package com.internconnect.publicspace;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);
    Page<Post> findByDeletedFalseAndVisibilityOrderByCreatedAtDesc(String visibility, Pageable pageable);
    long countByAuthorIdAndDeletedFalseAndCreatedAtAfter(Long authorId, Instant after);
}
