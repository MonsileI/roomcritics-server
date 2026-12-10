package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Board;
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
            ORDER BY b.boardId DESC
            """)
    List<Board> findAllWithUserByCategoryId(@Param("categoryId") Long categoryId);

    Optional<Board> findByBoardId(@Param("boardId") Long boardId);
}