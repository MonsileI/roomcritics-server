package com.cena.rcs.favorite.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Schema(description = "이상형 월드컵 랭킹 조회")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteRankingBulkResponseDto {
    private List<FavoriteBulkResponseDto> favoriteList;
}