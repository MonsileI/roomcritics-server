package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.BoardLike;
import com.cena.rcs.board.entity.BoardLikeId;
import com.cena.rcs.board.entity.CommentLike;
import com.cena.rcs.board.entity.CommentLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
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

    Long countByIdCommentId(Long CommentId);
    Boolean existsByIdUserIdAndIdCommentId(Long UserId, Long CommentId);
    Long deleteByIdUserIdAndIdCommentId(Long UserId, Long CommentId);
}