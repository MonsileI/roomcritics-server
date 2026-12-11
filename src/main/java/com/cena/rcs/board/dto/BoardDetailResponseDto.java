package com.cena.rcs.board.dto;

import com.cena.rcs.review.dto.ReviewResponseDto;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class BoardDetailResponseDto {
    private BoardContentDto board;
    private List<ReviewResponseDto> reviewList;
}