package com.cena.rcs.favorite.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "이상형 월드컵 단건 조회")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteSingleResponseDto {
    private Long boardId;
    private String title;
    private String content;
    private String picture;
    private Long pickCount;
    private Long like;
}