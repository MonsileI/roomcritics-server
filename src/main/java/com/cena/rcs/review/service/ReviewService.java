package com.cena.rcs.review.service;

import com.cena.rcs.review.dto.*;

import java.util.UUID;

public interface ReviewService {

    ReviewBulkResponseDto getContents(UUID uuid, Long boardId,Integer page,String sort);
    ReviewDetailResponseDto getContentDetail(UUID uuid,Long reviewId);
    ReviewDetailResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto);
    ReviewDetailResponseDto likeReview(UUID uuid,Long reviewId);

    ReviewBulkResponseDto deleteReview(UUID uuid, Long reviewId);

    ReviewDetailResponseDto updateContent(UUID uuid, ReviewUpdateRequestDto requestDto);
}