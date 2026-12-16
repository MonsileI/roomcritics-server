package com.cena.rcs.board.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "게시물 단건")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardSingleResponseDto {
    private Long boardId;
    private String nickname;
    private String title;
    private String writeDate;
    private Long like;
    private Boolean iLike;
}