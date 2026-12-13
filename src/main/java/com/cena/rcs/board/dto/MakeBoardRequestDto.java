package com.cena.rcs.board.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Schema(description = "글쓰기 DTO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MakeBoardRequestDto {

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