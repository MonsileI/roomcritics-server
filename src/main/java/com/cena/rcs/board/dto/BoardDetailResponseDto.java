package com.cena.rcs.board.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class BoardDetailResponseDto {
    private BoardContentDto board;
    private List<CommentResponseDto> commentList;
}