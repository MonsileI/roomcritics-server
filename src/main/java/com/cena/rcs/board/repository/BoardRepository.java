package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Board;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BoardRepository extends JpaRepository<Board, Long> {

    @Query("""
            SELECT b
            FROM Board b
            JOIN FETCH b.user
            WHERE b.category.categoryId = :categoryId
            """)
    Slice<Board> findSliceWithUserByCategoryId(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
        SELECT b
        FROM Board b
        JOIN FETCH b.user
        WHERE b.category.categoryId = :categoryId
        ORDER BY (SELECT COUNT(bl) FROM BoardLike bl WHERE bl.board = b) DESC,
                 b.createdAt DESC,
                 b.boardId DESC
        """)
    Slice<Board> findSliceOrderByLikesWithUserByCategoryId(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    Optional<Board> findByBoardId(@Param("boardId") Long boardId);
}