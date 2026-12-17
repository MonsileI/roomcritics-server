package com.cena.rcs.main.dto;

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
public class CategorySingleResponseDto {
    private Long categoryId;
    private String categoryName;
}