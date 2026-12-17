package com.cena.rcs.board.service;

import com.cena.rcs.board.dto.*;

import java.util.UUID;

public interface BoardService {
    BoardBulkResponseDto getContentsByCategory(UUID uuid, Long categoryId,Integer page,String sort);
    BoardDetailResponseDto createContent(UUID uuid, MakeBoardRequestDto requestDto);

    BoardDetailResponseDto getContentDetail(UUID uuid, Long boardId);

    BoardDetailResponseDto updateContent(UUID uuid, BoardUpdateRequestDto requestDto);

    BoardBulkResponseDto deleteContent(UUID uuid, Long boardId);
    BoardDetailResponseDto likeContent(UUID uuid, Long boardId);

}