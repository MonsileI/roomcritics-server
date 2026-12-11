package com.cena.rcs.review.service;

import com.cena.rcs.board.dto.BoardDetailResponseDto;
import com.cena.rcs.review.dto.MakeReviewRequestDto;

import java.util.UUID;

public interface ReviewService {

    BoardDetailResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto);
    BoardDetailResponseDto likeReview(UUID uuid,Long reviewId);

    BoardDetailResponseDto deleteReview(UUID uuid, Long reviewId);
}