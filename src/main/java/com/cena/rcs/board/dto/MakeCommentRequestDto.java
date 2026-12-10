package com.cena.rcs.board.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Schema(description = "댓글쓰기 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MakeCommentRequestDto {

    @Schema(description = "board_id", example = "1")
    private Long boardId;

    @Schema(description = "내용", example = "황토 강아지가 지구를 정복한 댓글이다.")
    private String content;

}