package com.cena.rcs.board.service;

import com.cena.rcs.board.dto.BoardSingleResponseDto;
import com.cena.rcs.board.dto.BoardBulkResponseDto;
import com.cena.rcs.board.dto.BoardUpdateRequestDto;
import com.cena.rcs.board.dto.MakeBoardRequestDto;

import java.util.UUID;

public interface BoardService {
    BoardBulkResponseDto getContentsByCategory(UUID uuid, Long categoryId,Integer page,String sort);
    BoardSingleResponseDto createContent(UUID uuid, MakeBoardRequestDto requestDto);

    BoardSingleResponseDto getContentDetail(UUID uuid, Long boardId);

    BoardSingleResponseDto updateContent(UUID uuid, BoardUpdateRequestDto requestDto);

    BoardBulkResponseDto deleteContent(UUID uuid, Long boardId);
    BoardSingleResponseDto likeContent(UUID uuid, Long boardId);

}