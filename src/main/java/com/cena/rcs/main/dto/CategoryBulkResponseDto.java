package com.cena.rcs.main.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "게시물 다건 조회")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryBulkResponseDto {
    private List<CategorySingleResponseDto> categoryList;
}