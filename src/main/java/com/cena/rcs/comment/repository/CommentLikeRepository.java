package com.cena.rcs.comment.repository;

import com.cena.rcs.comment.entity.CommentLike;
import com.cena.rcs.comment.entity.CommentLikeId;
import com.cena.rcs.comment.entity.CommentLike;
import com.cena.rcs.comment.entity.CommentLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface CommentLikeRepository extends JpaRepository<CommentLike, CommentLikeId> {

    interface CommentLikeCountProjection {
        Long getCommentId();
        Long getLikeCount();
    }

    @Query("""
            SELECT bl.id.commentId AS commentId, COUNT(bl) AS likeCount
            FROM CommentLike bl
            WHERE bl.id.commentId IN :commentIds
            GROUP BY bl.id.commentId
            """)
    List<CommentLikeCountProjection> countByCommentIds(@Param("commentIds") List<Long> commentIds);

    @Query("""
            SELECT bl.id.commentId
            FROM CommentLike bl
            WHERE bl.id.userId = :userId
              AND bl.id.commentId IN :commentIds
            """)
    Set<Long> findLikedCommentIdsByUserIdAndCommentIds(
            @Param("userId") Long userId,
            @Param("commentIds") List<Long> commentIds
    );

    Long countByIdCommentId(Long commentId);
    Boolean existsByIdUserIdAndIdCommentId(Long userId, Long commentId);
    Long deleteByIdUserIdAndIdCommentId(Long userId, Long commentId);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM CommentLike cl WHERE cl.id.commentId IN :commentIds")
    void deleteAllByCommentIds(@Param("commentIds") List<Long> commentIds);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM CommentLike cl WHERE cl.id.commentId = :commentId")
    void deleteAllByCommentId(@Param("commentId") Long commentId);
}