package com.cena.rcs.review.repository;

import com.cena.rcs.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("""
            SELECT r
            FROM Review r
            JOIN FETCH r.user
            WHERE r.board.boardId = :boardId
            ORDER BY r.reviewId ASC
            """)
    List<Review> findAllWithUserByBoardId(@Param("boardId") Long boardId);
    @Query("SELECT r.reviewId FROM Review r WHERE r.board.boardId = :boardId")
    List<Long> findReviewIdsByBoardId(@Param("boardId") Long boardId);
    void deleteAllByBoard_BoardId(Long boardId);
}