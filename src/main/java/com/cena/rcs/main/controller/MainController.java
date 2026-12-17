package com.cena.rcs.main.controller;

import com.cena.rcs.main.dto.CategoryBulkResponseDto;
import com.cena.rcs.main.service.MainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Main API", description = "메인 관리  API")
@RestController
@RequestMapping("/api/v1/main")
@RequiredArgsConstructor
public class MainController {

    private final MainService mainService;

    @Operation(summary = "카테고리 보기", description = "카테고리를 봅니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "보기 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청 파라미터")
    })
    @GetMapping("/")
    public ResponseEntity<CategoryBulkResponseDto> getContents(
            @AuthenticationPrincipal UUID uuid) {
        return ResponseEntity.ok(mainService.getCategory(uuid));
    }

}
