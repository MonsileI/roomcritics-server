package com.cena.rcs.main.service;

import com.cena.rcs.board.dto.BoardBulkResponseDto;
import com.cena.rcs.board.dto.BoardSingleResponseDto;
import com.cena.rcs.board.dto.BoardUpdateRequestDto;
import com.cena.rcs.board.dto.MakeBoardRequestDto;
import com.cena.rcs.main.dto.CategoryBulkResponseDto;

import java.util.UUID;

public interface MainService {
    CategoryBulkResponseDto getCategory(UUID uuid);

}