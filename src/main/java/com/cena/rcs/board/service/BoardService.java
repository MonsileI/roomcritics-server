package com.cena.rcs.board.service;

import com.cena.rcs.board.dto.BoardResponseDto;

import java.util.List;
import java.util.UUID;

public interface BoardService {
    BoardResponseDto getContentsByCategory(UUID uuid, Long categoryId);
}