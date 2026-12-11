package com.cena.rcs.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "댓글 쓰기 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MakeCommentRequestDto {

    @Schema(description = "review_id", example = "1")
    private Long reviewId;

    @Schema(description = "내용", example = "황토강아지 리뷰 잘봤어요~ 개웃겨요~")
    private String content;


}