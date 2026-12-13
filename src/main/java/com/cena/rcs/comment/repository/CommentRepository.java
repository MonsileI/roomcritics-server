package com.cena.rcs.comment.repository;

import com.cena.rcs.comment.entity.Comment;
import com.cena.rcs.review.entity.Review;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("""
            SELECT c
            FROM Comment c
            JOIN FETCH c.user
            WHERE c.review.reviewId = :reviewId
            ORDER BY c.commentId ASC
            """)
    List<Comment> findAllWithUserByReviewId(@Param("reviewId") Long reviewId);
    @Query("SELECT c.commentId FROM Comment c WHERE c.review.reviewId = :reviewId")
    List<Long> findCommentIdsByReviewId(@Param("reviewId") Long reviewId);
    void deleteAllByReview_ReviewId(Long reviewId);

    @Query("""
        SELECT c
        FROM Comment c
        JOIN FETCH c.user
        WHERE c.review.reviewId = :reviewId
        """)
    Slice<Comment> findSliceWithUserByReviewId(
            @Param("reviewId") Long reviewId,
            Pageable pageable
    );

    @Query("""
        SELECT c
        FROM Comment c
        JOIN FETCH c.user
        WHERE c.review.reviewId = :reviewId
        ORDER BY (SELECT COUNT(cl) FROM CommentLike cl WHERE cl.comment = c) DESC,
                 c.createdAt DESC,
                 c.commentId DESC
        """)
    Slice<Comment> findSliceOrderByLikesWithUserByReviewId(
            @Param("reviewId") Long reviewId,
            Pageable pageable
    );
}