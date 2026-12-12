package com.cena.rcs.favorite.dto;

import com.cena.rcs.board.entity.Category;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Schema(description = "이상형 월드컵 만들기 DTO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MakeFavoriteRequestDto {

    @Schema(description = "카테고리", example = "1")
    private Long categoryId;

    @Schema(description = "0 : 기본값(랜덤?) 1 : 좋아요 순 2 : 댓글순 3 : 날짜순", example = "1")
    private Long favoriteOrder;

    @Schema(description = "0 : 기본값(16강) 1. 8강 2. 16강 3. 32강 4. 64강", example = "1")
    private Long tournamentNumber;

}