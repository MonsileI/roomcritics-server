package com.cena.rcs.review.service;

import com.cena.rcs.review.dto.MakeReviewRequestDto;
import com.cena.rcs.review.dto.ReviewBulkResponseDto;
import com.cena.rcs.review.dto.ReviewSingleResponseDto;
import com.cena.rcs.review.dto.ReviewUpdateRequestDto;

import java.util.UUID;

public interface ReviewService {

    ReviewBulkResponseDto getContens(UUID uuid, Long boardId,Integer page,String sort);

    ReviewSingleResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto);
    ReviewSingleResponseDto likeReview(UUID uuid,Long reviewId);

    ReviewBulkResponseDto deleteReview(UUID uuid, Long reviewId);

    ReviewSingleResponseDto updateContent(UUID uuid, ReviewUpdateRequestDto requestDto);
}