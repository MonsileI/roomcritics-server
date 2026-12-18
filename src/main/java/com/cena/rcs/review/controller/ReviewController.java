package com.cena.rcs.review.controller;

import com.cena.rcs.board.dto.BoardDetailResponseDto;
import com.cena.rcs.board.dto.BoardSingleResponseDto;
import com.cena.rcs.board.dto.BoardUpdateRequestDto;
import com.cena.rcs.review.dto.*;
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

    @Operation(summary = "리뷰 보기", description = "리뷰(게시물별)를 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "보기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/")
    public ResponseEntity<ReviewBulkResponseDto> getContents(
            @AuthenticationPrincipal UUID uuid,
            @RequestParam("boardId") Long boardId,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "sort", defaultValue = "latest") String sort) {
        return ResponseEntity.ok(reviewService.getContents(uuid, boardId,page,sort));
    }

    @Operation(summary = "리뷰 상세 조회", description = "리뷰를 ID로 단건 상세 정보를 조회합니다.")
    @GetMapping("/{reviewId}")
    public ResponseEntity<ReviewDetailResponseDto> getContentDetail(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("reviewId") Long reviewId) {
        return ResponseEntity.ok(reviewService.getContentDetail(uuid, reviewId));
    }

    @Operation(summary = "리뷰 생성", description = "리뷰를 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/")
    public ResponseEntity<ReviewDetailResponseDto> createReview(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody MakeReviewRequestDto requestDto) {
        return ResponseEntity.ok(reviewService.createReview(uuid, requestDto));
    }

    @Operation(summary = "리뷰 좋아요", description = "리뷰를 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/{reviewId}/like")
    public ResponseEntity<ReviewDetailResponseDto> likeReview(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("reviewId") Long reviewId) {
        return ResponseEntity.ok(reviewService.likeReview(uuid,reviewId));
    }

    @Operation(summary = "리뷰 수정", description = "리뷰를 수정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "수정 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PutMapping("/")
    public ResponseEntity<ReviewDetailResponseDto> updateContent(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody ReviewUpdateRequestDto requestDto) {
        return ResponseEntity.ok(reviewService.updateContent(uuid, requestDto));
    }

    @Operation(summary = "리뷰 삭제", description = "리뷰를 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ReviewBulkResponseDto> deleteReview(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("reviewId") Long reviewId) {
        return ResponseEntity.ok(reviewService.deleteReview(uuid,reviewId));
    }
}
