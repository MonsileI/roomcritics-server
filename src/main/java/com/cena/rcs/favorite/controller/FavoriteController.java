package com.cena.rcs.favorite.controller;

import com.cena.rcs.favorite.dto.FavoriteBulkResponseDto;
import com.cena.rcs.favorite.dto.FavoriteRankingBulkResponseDto;
import com.cena.rcs.favorite.dto.MakeFavoriteRequestDto;
import com.cena.rcs.favorite.service.FavoriteService;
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

@Tag(name = "Favorite API", description = "이상형 월드컵 관리  API")
@RestController
@RequestMapping("/api/v1/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "이상형 월드컵 순위 보기", description = "이상형 월드컵 순위를 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "보기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/")
    public ResponseEntity<FavoriteRankingBulkResponseDto> getFavoriteRanking(
            @AuthenticationPrincipal UUID uuid) {
        return ResponseEntity.ok(favoriteService.getFavoriteRanking(uuid));
    }
    @Operation(summary = "이상형 월드컵 1등 등극", description = "이상형 월드컵 1등 줍니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @PostMapping("/{boardId}")
    public ResponseEntity<FavoriteBulkResponseDto> putFavoriteContent(
            @AuthenticationPrincipal UUID uuid,
            @PathVariable("boardId") Long boardId) {
        return ResponseEntity.ok(favoriteService.putFavoriteContent(uuid, boardId));
    }

    @Operation(summary = "이상형 월드컵 만들기", description = "이상형 월드컵을 만듭니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "생성 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/worldcup")
    public ResponseEntity<FavoriteBulkResponseDto> makeFavoriteWorldCup(
            @AuthenticationPrincipal UUID uuid,
            @Valid @ModelAttribute MakeFavoriteRequestDto requestDto) {
        return ResponseEntity.ok(favoriteService.makeFavoriteWorldCup(uuid, requestDto));
    }

}
