package com.cena.rcs.board.serviceImpl;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.board.service.BoardService;
import com.cena.rcs.review.dto.ReviewResponseDto;
import com.cena.rcs.review.repository.ReviewRepository;
import com.cena.rcs.review.entity.Review;
import com.cena.rcs.review.repository.ReviewLikeRepository;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

    @Override
    public BoardResponseDto getContentsByCategory(UUID uuid, Long categoryId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildBoardResponse(user, categoryId);
    }

    @Override
    @Transactional
    public BoardResponseDto createContent(UUID uuid, MakeBoardRequestDto requestDto) {
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Board content = Board.builder()
                .title(requestDto.getTitle())
                .contents(requestDto.getContent())
                .category(category)
                .user(user)
                .build();

        boardRepository.save(content);

        return buildBoardResponse(user, requestDto.getCategoryId());
    }

    @Override
    public BoardDetailResponseDto getContentDetail(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildBoardDetailResponse(user, boardId);
    }

    @Override
    @Transactional
    public BoardDetailResponseDto likeContent(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Long deleted = boardLikeRepository.deleteByIdUserIdAndIdBoardId(user.getPk(),boardId);
        //삭제가 되지 않는다면 저장
        if(deleted == null || deleted==0L){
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
    public BoardResponseDto deleteContent(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Board board = boardRepository.findByBoardId(boardId).
                orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
        if (!Objects.equals(user.getPk(), board.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        // 1. 해당 게시글의 댓글 ID 목록 조회
        List<Long> reviewIds = reviewRepository.findReviewIdsByBoardId(boardId); // 또는 댓글 조회 후 ID 추출
        // 2. 댓글이 있으면 댓글 좋아요 먼저 삭제
        if (!reviewIds.isEmpty()) {
            reviewLikeRepository.deleteAllByReviewIds(reviewIds);
        }
        // 3. 댓글 삭제
        reviewRepository.deleteAllByBoard_BoardId(boardId);
        // 4. 게시글 좋아요 삭제
        boardLikeRepository.deleteAllByIdBoardId(boardId);
        // 5. 게시글 삭제
        boardRepository.delete(board);

        Long categoryId = board.getCategory().getCategoryId(); // 실제 카테고리 ID getter에 맞게 확인

        return buildBoardResponse(user, categoryId);
    }

    private BoardResponseDto buildBoardResponse(User user, Long categoryId) {
        List<Board> boards = boardRepository.findAllWithUserByCategoryId(categoryId);

        if (boards.isEmpty()) {
            return BoardResponseDto.builder()
                    .boardList(List.of())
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

        List<BoardContentDto> boardList = boards.stream()
                .map(board -> {
                    Long boardId = board.getBoardId();
                    Long likeCount = likeCountMap.getOrDefault(boardId, 0L);
                    Boolean likedByMe = likedBoardIds.contains(boardId);
                    return toBoardContentDto(board, likeCount, likedByMe);
                })
                .toList();

        return BoardResponseDto.builder()
                .boardList(boardList)
                .build();
    }

    private BoardDetailResponseDto buildBoardDetailResponse(User user, Long boardId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));

        Long likeCountObj = boardLikeRepository.countByIdBoardId(boardId);
        Boolean likedObj = boardLikeRepository.existsByIdUserIdAndIdBoardId(
                user.getPk(), boardId
        );

        Long boardLikeCount = likeCountObj != null ? likeCountObj : 0L;
        Boolean boardLikedByMe = Boolean.TRUE.equals(likedObj);

        BoardContentDto boardDto = toBoardContentDto(board, boardLikeCount, boardLikedByMe);

        List<Review> reviews = reviewRepository.findAllWithUserByBoardId(boardId);

        List<Long> reviewIds = reviews.stream()
                .map(Review::getReviewId)
                .toList();

        Map<Long, Long> likeCountMap = reviewLikeRepository.countByReviewIds(reviewIds).stream()
                .collect(Collectors.toMap(
                        ReviewLikeRepository.ReviewLikeCountProjection::getReviewId,
                        ReviewLikeRepository.ReviewLikeCountProjection::getLikeCount
                ));

        Set<Long> likedBoardIds = reviewLikeRepository.findLikedReviewIdsByUserIdAndReviewIds(
                user.getPk(), reviewIds
        );

        List<ReviewResponseDto> reviewList = reviews.stream()
                .map(review -> {
                    Long reviewId = review.getReviewId();
                    Long likeCount = likeCountMap.getOrDefault(reviewId, 0L);
                    Boolean likedByMe = likedBoardIds.contains(reviewId);
                    return toBoardReviewDto(review, likeCount, likedByMe);
                })
                .toList();

        return BoardDetailResponseDto.builder()
                .board(boardDto)
                .reviewList(reviewList)
                .build();
    }
    private ReviewResponseDto toBoardReviewDto(Review review, long likeCount, Boolean likeByMe){
        return ReviewResponseDto.builder()
                .reviewId(review.getReviewId())
                .nickname(review.getUser().getNickName())
                .longReview(review.getLongContent())
                .shortReview(review.getShortContent())
                .writeDate(review.getCreatedAt() != null ? review.getCreatedAt().toString() : null)
                .like(likeCount)
                .iLike(likeByMe)
                .build();
    }

    private BoardContentDto toBoardContentDto(Board board, long likeCount, boolean likedByMe) {
        return BoardContentDto.builder()
                .boardId(board.getBoardId())
                .nickname(board.getUser().getNickName())
                .content(board.getContents())
                .title(board.getTitle())
                .writeDate(board.getCreatedAt() != null ? board.getCreatedAt().toString() : null)
                .like(likeCount)
                .iLike(likedByMe)
                .build();
    }
}