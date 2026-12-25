package com.internconnect.publicspace;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;

public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);
    Page<Post> findByDeletedFalseAndVisibilityOrderByCreatedAtDesc(String visibility, Pageable pageable);

    @Query("""
            select p from Post p
            where p.deleted = false
              and (p.visibility = 'PUBLIC' or p.authorId in :visibleAuthorIds)
            order by p.createdAt desc
            """)
    Page<Post> findVisibleToAuthors(@Param("visibleAuthorIds") Collection<Long> visibleAuthorIds, Pageable pageable);


    @Query("""
            select p from Post p
            where p.deleted = false
              and lower(p.content) like lower(concat('%#', :tag, '%'))
              and (p.visibility = 'PUBLIC' or p.authorId in :visibleAuthorIds)
            order by p.createdAt desc
            """)
    Page<Post> findVisibleByHashtag(@Param("tag") String tag,
                                    @Param("visibleAuthorIds") Collection<Long> visibleAuthorIds,
                                    Pageable pageable);

    @Query("""
            select p from Post p
            where p.deleted = false
              and lower(p.content) like lower(concat('%#', :tag, '%'))
            order by p.createdAt desc
            """)
    Page<Post> findAllByHashtag(@Param("tag") String tag, Pageable pageable);

    @Query("""
            select p from Post p
            where p.deleted = false
              and lower(p.content) like lower(concat('%#', :tag, '%'))
              and p.visibility = 'PUBLIC'
            order by p.createdAt desc
            """)
    Page<Post> findPublicByHashtag(@Param("tag") String tag, Pageable pageable);

    long countByAuthorIdAndDeletedFalseAndCreatedAtAfter(Long authorId, Instant after);
}
