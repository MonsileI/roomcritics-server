package com.cena.rcs.board.serviceImpl;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.board.service.BoardService;
import com.cena.rcs.common.service.ImageStorageService;
import com.cena.rcs.review.repository.ReviewRepository;
import com.cena.rcs.review.repository.ReviewLikeRepository;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final BoardLikeRepository boardLikeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository reviewLikeRepository;
    private final ImageStorageService imageStorageService;

    private static final int DEFAULT_PAGE_SIZE = 10;

    @Override
    public BoardBulkResponseDto getContentsByCategory(UUID uuid, Long categoryId, Integer page, String sort) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildBoardBulkResponse(user, categoryId, page, sort);
    }

    @Override
    @Transactional
    public BoardDetailResponseDto createContent(UUID uuid, MakeBoardRequestDto requestDto) {
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        String picturePath = imageStorageService.store(requestDto.getPicture(), "boards");
        Board content = Board.builder()
                .title(requestDto.getTitle())
                .contents(requestDto.getContent())
                .category(category)
                .picture(picturePath)
                .user(user)
                .build();

        boardRepository.save(content);

        return buildBoardDetailResponse(user, content.getBoardId());
    }

    @Override
    public BoardDetailResponseDto getContentDetail(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildBoardDetailResponse(user, boardId);
    }

    @Override
    @Transactional
    public BoardDetailResponseDto updateContent(UUID uuid, BoardUpdateRequestDto requestDto) {
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Board board = boardRepository.findById(requestDto.getBoardId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));

        if (!Objects.equals(user.getPk(), board.getUser().getPk())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        String oldPicturePath = board.getPicture();
        String newPicturePath = imageStorageService.store(requestDto.getPicture(), "boards");
        board.updateContent(requestDto.getTitle(), requestDto.getContent());

        if (newPicturePath != null) {
            board.updatePicture(newPicturePath);
            imageStorageService.delete(oldPicturePath);
        }
        return buildBoardDetailResponse(user, requestDto.getBoardId());
    }

    @Override
    @Transactional
    public BoardDetailResponseDto likeContent(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Long deleted = boardLikeRepository.deleteByIdUserIdAndIdBoardId(user.getPk(), boardId);
        if (deleted == null || deleted == 0L) {
            Board board = boardRepository.findByBoardId(boardId)
                    .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));

            BoardLike boardLike = BoardLike.builder()
                    .user(user)
                    .board(board)
                    .build();
            boardLikeRepository.save(boardLike);
        }
        return buildBoardDetailResponse(user, boardId);
    }

    @Override
    @Transactional
    public BoardBulkResponseDto deleteContent(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Board board = boardRepository.findByBoardId(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
        if (!Objects.equals(user.getPk(), board.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        List<Long> reviewIds = reviewRepository.findReviewIdsByBoardId(boardId);
        if (!reviewIds.isEmpty()) {
            reviewLikeRepository.deleteAllByReviewIds(reviewIds);
        }
        reviewRepository.deleteAllByBoard_BoardId(boardId);
        boardLikeRepository.deleteAllByIdBoardId(boardId);
        boardRepository.delete(board);

        String picturePath = board.getPicture();
        imageStorageService.delete(picturePath);

        Long categoryId = board.getCategory().getCategoryId();

        return buildBoardBulkResponse(user, categoryId, 0, "latest");
    }

    private BoardBulkResponseDto buildBoardBulkResponse(User user, Long categoryId, Integer page, String sort) {
        int safePage = Math.max(page != null ? page : 0, 0);

        Slice<Board> boardSlice = fetchBoardSlice(categoryId, safePage, sort);
        List<Board> boards = boardSlice.getContent();

        if (boards.isEmpty()) {
            return BoardBulkResponseDto.builder()
                    .boardList(List.of())
                    .hasNext(false)
                    .hasPrev(false)
                    .build();
        }

        List<Long> boardIds = boards.stream()
                .map(Board::getBoardId)
                .toList();

        Map<Long, Long> likeCountMap = boardLikeRepository.countByBoardIds(boardIds).stream()
                .collect(Collectors.toMap(
                        BoardLikeRepository.BoardLikeCountProjection::getBoardId,
                        BoardLikeRepository.BoardLikeCountProjection::getLikeCount
                ));

        Set<Long> likedBoardIds = boardLikeRepository.findLikedBoardIdsByUserIdAndBoardIds(
                user.getPk(), boardIds
        );

        List<BoardSingleResponseDto> boardList = boards.stream()
                .map(board -> {
                    Long boardId = board.getBoardId();
                    Long likeCount = likeCountMap.getOrDefault(boardId, 0L);
                    Boolean likedByMe = likedBoardIds.contains(boardId);
                    return toBoardSingleDto(board, likeCount, likedByMe);
                })
                .toList();

        return BoardBulkResponseDto.builder()
                .boardList(boardList)
                .hasNext(boardSlice.hasNext())
                .hasPrev(boardSlice.hasPrevious())
                .build();
    }

    private BoardDetailResponseDto buildBoardDetailResponse(User user, Long boardId) {
        Board board = boardRepository.findByBoardId(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));

        Long likeCountObj = boardLikeRepository.countByIdBoardId(boardId);
        Boolean likedObj = boardLikeRepository.existsByIdUserIdAndIdBoardId(
                user.getPk(), boardId
        );

        long likeCount = likeCountObj != null ? likeCountObj : 0L;
        boolean likedByMe = Boolean.TRUE.equals(likedObj);

        return toBoardDetailDto(board, likeCount, likedByMe);
    }
    private BoardDetailResponseDto toBoardDetailDto(Board board, long likeCount, boolean likedByMe) {
        return BoardDetailResponseDto.builder()
                .boardId(board.getBoardId())
                .nickname(board.getUser().getNickName())
                .content(board.getContents())
                .title(board.getTitle())
                .picture(board.getPicture())
                .writeDate(board.getCreatedAt() != null ? board.getCreatedAt().toString() : null)
                .like(likeCount)
                .iLike(likedByMe)
                .build();
    }
    private BoardSingleResponseDto toBoardSingleDto(Board board, long likeCount, boolean likedByMe) {
        return BoardSingleResponseDto.builder()
                .boardId(board.getBoardId())
                .nickname(board.getUser().getNickName())
                .title(board.getTitle())
                .writeDate(board.getCreatedAt() != null ? board.getCreatedAt().toString() : null)
                .like(likeCount)
                .iLike(likedByMe)
                .build();
    }

    private Slice<Board> fetchBoardSlice(Long categoryId, int safePage, String sortType) {
        String normalizedSort = (sortType == null || sortType.isBlank()) ? "latest" : sortType;

        return switch (normalizedSort) {
            case "likes" -> {
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE);
                yield boardRepository.findSliceOrderByLikesWithUserByCategoryId(categoryId, pageable);
            }
            default -> {
                Sort sort = Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("boardId")
                );
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE, sort);
                yield boardRepository.findSliceWithUserByCategoryId(categoryId, pageable);
            }
        };
    }
}