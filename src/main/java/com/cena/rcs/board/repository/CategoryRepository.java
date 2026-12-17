package com.cena.rcs.board.repository;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.board.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Override
    List<Category> findAll();
}