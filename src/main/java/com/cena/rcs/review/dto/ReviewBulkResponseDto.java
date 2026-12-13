package com.cena.rcs.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
@Schema(description = "리뷰 다건조회")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewBulkResponseDto {
    private List<ReviewSingleResponseDto> reviewList;
    private Boolean hasNext;
    private Boolean hasPrev;
}