package com.cena.rcs.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "리뷰 상세보기")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewSingleResponseDto {
    private Long reviewId;
    private String shortReview;
    private Long like;
    private Boolean iLike;
}