package com.cena.rcs.board.serviceImpl;

import com.cena.rcs.board.dto.BoardDetailDto;
import com.cena.rcs.board.dto.BoardResponseDto;
import com.cena.rcs.board.entity.Board;
import com.cena.rcs.board.repository.BoardLikeRepository;
import com.cena.rcs.board.repository.BoardRepository;
import com.cena.rcs.board.service.BoardService;
import com.cena.rcs.global.jwt.JwtTokenProvider;
import com.cena.rcs.user.dto.*;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
// 필드 주입에 추가


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final BoardLikeRepository boardLikeRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public BoardResponseDto getContentsByCategory(UUID uuid,Long categoryId) {

        // 4. UUID로 회원 조회
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        // 2. 카테고리로 게시물 목록 조회
        List<Board> boards = boardRepository.findAllByCategory_CategoryId(categoryId);
        // Category 엔티티 연관관계라면: boardRepository.findAllByCategory_Id(categoryId)

        // 3. 각 게시물의 작성자 nickName을 꺼내 DTO 리스트로 변환
        List<BoardDetailDto> boardList = boards.stream()
                .map(board -> {
                    long likeCount = boardLikeRepository.countByIdBoardId(board.getBoardId());
                    boolean likedByMe = boardLikeRepository.existsByIdUserIdAndIdBoardId(
                            user.getPk(), board.getBoardId()
                    );

                    return BoardDetailDto.builder()
                            .seq(board.getBoardId())
                            .nickname(board.getUser().getNickName())
                            .content(board.getContents())
                            .title(board.getTitle())
                            .writeDate(board.getCreatedAt() != null ? board.getCreatedAt().toString() : null)
                            .like(likeCount)
                            .iLike(likedByMe)
                            .build();
                })
                .toList();
        // 6. BoardResponseDto로 감싸서 반환
        return BoardResponseDto.builder()
                .boardList(boardList)
                .build();
    }
}