package com.cena.rcs.review.repository;

import com.cena.rcs.review.entity.ReviewLike;
import com.cena.rcs.review.entity.ReviewLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface ReviewLikeRepository extends JpaRepository<ReviewLike, ReviewLikeId> {

    interface ReviewLikeCountProjection {
        Long getReviewId();
        Long getLikeCount();
    }

    @Query("""
            SELECT bl.id.reviewId AS reviewId, COUNT(bl) AS likeCount
            FROM ReviewLike bl
            WHERE bl.id.reviewId IN :reviewIds
            GROUP BY bl.id.reviewId
            """)
    List<ReviewLikeCountProjection> countByReviewIds(@Param("reviewIds") List<Long> reviewIds);

    @Query("""
            SELECT bl.id.reviewId
            FROM ReviewLike bl
            WHERE bl.id.userId = :userId
              AND bl.id.reviewId IN :reviewIds
            """)
    Set<Long> findLikedReviewIdsByUserIdAndReviewIds(
            @Param("userId") Long userId,
            @Param("reviewIds") List<Long> reviewIds
    );

    Long countByIdReviewId(Long reviewId);
    Boolean existsByIdUserIdAndIdReviewId(Long userId, Long reviewId);
    Long deleteByIdUserIdAndIdReviewId(Long userId, Long reviewId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM ReviewLike cl WHERE cl.id.reviewId IN :reviewIds")
    void deleteAllByReviewIds(@Param("reviewIds") List<Long> reviewIds);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM ReviewLike cl WHERE cl.id.reviewId = :reviewId")
    void deleteAllByReviewId(@Param("reviewId") Long reviewId);
}