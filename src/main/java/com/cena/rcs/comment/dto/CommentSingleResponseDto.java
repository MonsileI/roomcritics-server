package com.cena.rcs.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "댓글 상세보기")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentSingleResponseDto {
    private Long commentId;
    private String nickname;
    private String content;
    private String writeDate;
    private Long like;
    private Boolean iLike;
}