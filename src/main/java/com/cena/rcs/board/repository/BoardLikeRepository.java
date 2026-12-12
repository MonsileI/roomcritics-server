package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.BoardLike;
import com.cena.rcs.board.entity.BoardLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface BoardLikeRepository extends JpaRepository<BoardLike, BoardLikeId> {

    interface BoardLikeCountProjection {
        Long getBoardId();
        Long getLikeCount();
    }

    @Query("""
            SELECT bl.id.boardId AS boardId, COUNT(bl) AS likeCount
            FROM BoardLike bl
            WHERE bl.id.boardId IN :boardIds
            GROUP BY bl.id.boardId
            """)
    List<BoardLikeCountProjection> countByBoardIds(@Param("boardIds") List<Long> boardIds);

    @Query("""
            SELECT bl.id.boardId
            FROM BoardLike bl
            WHERE bl.id.userId = :userId
              AND bl.id.boardId IN :boardIds
            """)
    Set<Long> findLikedBoardIdsByUserIdAndBoardIds(
            @Param("userId") Long userId,
            @Param("boardIds") List<Long> boardIds
    );

    Long countByIdBoardId(Long BoardId);
    Boolean existsByIdUserIdAndIdBoardId(Long UserId, Long BoardId);
    Long deleteByIdUserIdAndIdBoardId(Long UserId, Long BoardId);

    void deleteAllByIdBoardId(Long BoardId);
}