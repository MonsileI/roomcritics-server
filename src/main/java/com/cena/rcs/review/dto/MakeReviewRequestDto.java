package com.cena.rcs.review.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "리뷰쓰기 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MakeReviewRequestDto {

    @Schema(description = "board_id", example = "1")
    private Long boardId;

    @Schema(description = "내용", example = "황토 강아지가 지구를 정복한 리뷰이다.")
    private String shortContent;

    @Schema(description = "내용", example = "황토 강아지가 지구를 정복한 꽤 긴 리뷰에 대한 설명이다.")
    private String longContent;

}