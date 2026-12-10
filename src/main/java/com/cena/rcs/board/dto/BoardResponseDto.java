package com.cena.rcs.board.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class BoardResponseDto {
    private List<BoardContentDto> boardList;
}