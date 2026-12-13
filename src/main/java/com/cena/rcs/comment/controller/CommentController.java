package com.cena.rcs.comment.controller;

import com.cena.rcs.comment.dto.CommentBulkResponseDto;
import com.cena.rcs.comment.dto.CommentUpdateRequestDto;
import com.cena.rcs.comment.service.CommentService;
import com.cena.rcs.comment.dto.MakeCommentRequestDto;
import com.cena.rcs.review.dto.ReviewSingleResponseDto;
import com.cena.rcs.review.dto.ReviewUpdateRequestDto;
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

@Tag(name = "Comment API", description = "댓글 관리  API")
@RestController
@RequestMapping("/api/v1/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;


    @Operation(summary = "댓글 보기", description = "댓글(리뷰별)을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "보기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/")
    public ResponseEntity<CommentBulkResponseDto> getContents(
            @AuthenticationPrincipal UUID uuid,
            @RequestParam("reviewId") Long reviewId,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "sort", defaultValue = "latest") String sort){
        return ResponseEntity.ok(commentService.getContents(uuid, reviewId,page,sort));
    }
    @Operation(summary = "댓글 생성", description = "댓글을 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/")
    public ResponseEntity<CommentBulkResponseDto> createComment(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody MakeCommentRequestDto requestDto) {
        return ResponseEntity.ok(commentService.createComment(uuid, requestDto));
    }

    @Operation(summary = "댓글 좋아요", description = "댓글을 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/{commentId}/like")
    public ResponseEntity<CommentBulkResponseDto> likeComment(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(commentService.likeComment(uuid,commentId));
    }

    @Operation(summary = "댓글 삭제", description = "리뷰를 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @DeleteMapping("/{commentId}")
    public ResponseEntity<CommentBulkResponseDto> deleteComment(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(commentService.deleteComment(uuid,commentId));
    }

    @Operation(summary = "댓글 수정", description = "댓글을 수정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "수정 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PutMapping("/")
    public ResponseEntity<CommentBulkResponseDto> updateContent(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody CommentUpdateRequestDto requestDto) {
        return ResponseEntity.ok(commentService.updateContent(uuid, requestDto));
    }
}
