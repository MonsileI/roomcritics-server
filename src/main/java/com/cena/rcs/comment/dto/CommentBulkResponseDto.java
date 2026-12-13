package com.cena.rcs.comment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
@Schema(description = "댓글 다건조회")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentBulkResponseDto {
    private List<CommentSingleResponseDto> commentList;
    private Boolean hasNext;
    private Boolean hasPrev;
}