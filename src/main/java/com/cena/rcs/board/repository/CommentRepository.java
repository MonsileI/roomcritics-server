package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    @Query("""
            SELECT c
            FROM Comment c
            JOIN FETCH c.user
            WHERE c.board.boardId = :boardId
            ORDER BY c.commentId ASC
            """)
    List<Comment> findAllWithUserByBoardId(@Param("boardId") Long boardId);
}