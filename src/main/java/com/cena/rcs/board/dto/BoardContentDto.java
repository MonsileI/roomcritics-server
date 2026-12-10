package com.cena.rcs.board.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "게시물 상세보기")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardContentDto {
    private Long boardId;
    private String nickname;
    private String title;
    private String content;
    private String picture;
    private String writeDate;
    private Long like;
    private Boolean iLike;
}