package com.cena.rcs.board.controller;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.service.BoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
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

    @Operation(summary = "게시물 보기", description = "게시물(카테고리별)을 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "보기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/")
    public ResponseEntity<BoardBulkResponseDto> getContents(
            @AuthenticationPrincipal UUID uuid,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "sort", defaultValue = "latest") String sort) {
        return ResponseEntity.ok(boardService.getContentsByCategory(uuid, categoryId,page,sort));
    }
    @Operation(summary = "게시물 생성", description = "게시물을 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping(value = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BoardDetailResponseDto> createContent(
            @AuthenticationPrincipal UUID uuid,
            @Valid @ModelAttribute MakeBoardRequestDto requestDto) {
        return ResponseEntity.ok(boardService.createContent(uuid, requestDto));
    }
    @Operation(summary = "게시물 상세 조회", description = "게시물 ID로 단건 상세 정보를 조회합니다.")
    @GetMapping("/{boardId}")
    public ResponseEntity<BoardDetailResponseDto> getContentDetail(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(boardService.getContentDetail(uuid, boardId));
    }

    @Operation(summary = "게시물 삭제", description = "게시물을 삭제합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @DeleteMapping("/{boardId}")
    public ResponseEntity<BoardBulkResponseDto> deleteContent(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(boardService.deleteContent(uuid, boardId));
    }

    @Operation(summary = "게시물 수정", description = "게시물을 수정합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "수정 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PutMapping("/")
    public ResponseEntity<BoardDetailResponseDto> updateContent(
            @AuthenticationPrincipal UUID uuid,
            @Valid @RequestBody BoardUpdateRequestDto requestDto) {
        return ResponseEntity.ok(boardService.updateContent(uuid, requestDto));
    }

    @Operation(summary = "게시물 좋아요", description = "게시물을 좋아하거나 싫어합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/{boardId}/like")
    public ResponseEntity<BoardDetailResponseDto> likeContent(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(boardService.likeContent(uuid,boardId));
    }
}
