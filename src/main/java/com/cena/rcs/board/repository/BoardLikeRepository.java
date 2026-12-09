package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.board.entity.BoardLike;
import com.cena.rcs.board.entity.BoardLikeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoardLikeRepository extends JpaRepository<BoardLike, Long> {
    long countByIdBoardId(Long boardId);

    boolean existsByIdUserIdAndIdBoardId(Long userId, Long boardId);
}