package com.cena.rcs.board.controller;

import com.cena.rcs.board.dto.BoardResponseDto;
import com.cena.rcs.board.service.BoardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

}
