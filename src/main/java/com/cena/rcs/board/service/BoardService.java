package com.cena.rcs.board.service;

import com.cena.rcs.board.dto.BoardDetailResponseDto;
import com.cena.rcs.board.dto.BoardResponseDto;
import com.cena.rcs.board.dto.MakeBoardRequestDto;

import java.util.UUID;

public interface BoardService {
    BoardResponseDto getContentsByCategory(UUID uuid, Long categoryId);
    BoardResponseDto createContent(UUID uuid,MakeBoardRequestDto requestDto);

    BoardDetailResponseDto getContentDetail(UUID uuid, Long boardId);
    BoardDetailResponseDto likeContent(UUID uuid, Long boardId);
    BoardResponseDto deleteContent(UUID uuid, Long boardId);

}