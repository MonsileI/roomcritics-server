package com.cena.rcs.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Schema(description = "리뷰 상세보기")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDetailResponseDto {
    private Long reviewId;
    private String nickname;
    private String shortReview;
    private String longReview;
    private LocalDateTime writeDate;
    private Long like;
    private Boolean iLike;
}