package com.cena.rcs.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "리뷰 수정 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewUpdateRequestDto {

    @Schema(description = "PK", example = "1")
    private Long reviewId;


    @Schema(description = "짧은 리뷰", example = "황토 강아지가 지구를 정복했다.")
    private String shortContent;

    @Schema(description = "긴 리뷰", example = "황토 강아지가 지구를 정복했다라는 말에 대한 긴 리뷰, 보충설명.")
    private String longContent;

}