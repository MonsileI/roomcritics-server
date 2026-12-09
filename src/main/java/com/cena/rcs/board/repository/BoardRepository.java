package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BoardRepository extends JpaRepository<Board, Long> {
    List<Board> findAllByCategory_CategoryId(Long categoryId);
}