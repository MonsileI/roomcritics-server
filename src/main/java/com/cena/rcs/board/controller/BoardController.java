package com.cena.rcs.board.controller;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.service.BoardService;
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

@Tag(name = "Board API", description = "게시판 관리  API")
@RestController
@RequestMapping("/api/v1/board")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;


    @GetMapping("/contents")
    public ResponseEntity<BoardResponseDto> getContents(
            @AuthenticationPrincipal UUID uuid,
            @RequestParam("categoryId") Long categoryId) {
        return ResponseEntity.ok(boardService.getContentsByCategory(uuid, categoryId));
    }
    @Operation(summary = "게시물 생성", description = "게시물을 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/contents")
    public ResponseEntity<BoardResponseDto> createContent(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody MakeBoardRequestDto requestDto) {
        return ResponseEntity.ok(boardService.createContent(uuid, requestDto));
    }
    @Operation(summary = "게시물 상세 조회", description = "게시물 ID로 단건 상세 정보를 조회합니다.")
    @GetMapping("/contents/{boardId}")
    public ResponseEntity<BoardDetailResponseDto> getContentDetail(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(boardService.getContentDetail(uuid, boardId));
    }
    @Operation(summary = "게시물 좋아요", description = "게시물을 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/content-like/{boardId}")
    public ResponseEntity<BoardDetailResponseDto> likeContent(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(boardService.likeContent(uuid,boardId));
    }

    @Operation(summary = "댓글 생성", description = "댓글을 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/comment")
    public ResponseEntity<BoardDetailResponseDto> createComment(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody MakeCommentRequestDto requestDto) {
        return ResponseEntity.ok(boardService.createComment(uuid, requestDto));
    }

    @Operation(summary = "댓글 좋아요", description = "댓글을 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/comment-like/{commentId}")
    public ResponseEntity<BoardDetailResponseDto> likeComment(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("commentId") Long commentId) {
        return ResponseEntity.ok(boardService.likeComment(uuid,commentId));
    }
}
