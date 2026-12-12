package com.cena.rcs.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "댓글 수정 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentUpdateRequestDto {

    @Schema(description = "PK", example = "1")
    private Long commentId;

    @Schema(description = "내용", example = "황토 강아지가 지구를 정복했다는 게시판에 대한 리뷰에 대한 댓글입니다.")
    private String content;
}