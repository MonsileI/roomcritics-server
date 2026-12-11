package com.cena.rcs.review.controller;

import com.cena.rcs.board.dto.BoardDetailResponseDto;
import com.cena.rcs.review.dto.MakeReviewRequestDto;
import com.cena.rcs.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Review API", description = "리뷰 관리  API")
@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "리뷰 생성", description = "리뷰를 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/review")
    public ResponseEntity<BoardDetailResponseDto> createReview(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody MakeReviewRequestDto requestDto) {
        return ResponseEntity.ok(reviewService.createReview(uuid, requestDto));
    }

    @Operation(summary = "리뷰 좋아요", description = "리뷰를 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/comment-like/{reviewId}")
    public ResponseEntity<BoardDetailResponseDto> likeReview(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("reviewId") Long reviewId) {
        return ResponseEntity.ok(reviewService.likeReview(uuid,reviewId));
    }

    @Operation(summary = "리뷰 삭제", description = "리뷰를 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<BoardDetailResponseDto> deleteComment(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("reviewId") Long reviewId) {
        return ResponseEntity.ok(reviewService.deleteReview(uuid,reviewId));
    }
}
