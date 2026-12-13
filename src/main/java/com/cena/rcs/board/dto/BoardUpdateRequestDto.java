package com.cena.rcs.board.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "게시물 수정 DTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardUpdateRequestDto {

    @Schema(description = "PK", example = "1")
    private Long boardId;

    @Schema(description = "제목", example = "황토 강아지 만세")
    @NotBlank(message = "제목은 필수 입력 값입니다.")
    private String title;

    @Schema(description = "카테고리", example = "1")
    private Long categoryId;

    @Schema(description = "그림")
    private MultipartFile picture;

    @Schema(description = "내용", example = "황토 강아지가 지구를 정복했다.")
    private String content;
}