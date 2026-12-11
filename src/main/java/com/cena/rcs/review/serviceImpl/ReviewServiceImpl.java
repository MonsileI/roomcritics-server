package com.cena.rcs.review.serviceImpl;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.review.dto.MakeReviewRequestDto;
import com.cena.rcs.review.dto.ReviewResponseDto;
import com.cena.rcs.review.entity.Review;
import com.cena.rcs.review.entity.ReviewLike;
import com.cena.rcs.review.repository.ReviewLikeRepository;
import com.cena.rcs.review.repository.ReviewRepository;
import com.cena.rcs.review.service.ReviewService;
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
public class ReviewServiceImpl implements ReviewService {

    private final BoardRepository boardRepository;
    private final BoardLikeRepository boardLikeRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository reviewLikeRepository;

    @Override
    @Transactional
    public BoardDetailResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto) {

        Board board = boardRepository.findByBoardId(requestDto.getBoardId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));


        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Review content = Review.builder()
                .shortContent(requestDto.getShortContent())
                .longContent(requestDto.getLongContent())
                .user(user)
                .board(board)
                .build();

        reviewRepository.save(content);

        return buildBoardDetailResponse(user, requestDto.getBoardId());
    }

    @Override
    @Transactional
    public BoardDetailResponseDto likeReview(UUID uuid, Long reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Long deleted = reviewLikeRepository.deleteByIdUserIdAndIdReviewId(user.getPk(),reviewId);
        //삭제가 되지 않는다면 저장
        if(deleted == null ||deleted==0L){

            ReviewLike reviewLike = ReviewLike.builder()
                    .user(user)
                    .review(review)
                    .build();
            reviewLikeRepository.save(reviewLike);
        }
        return buildBoardDetailResponse(user, review.getBoard().getBoardId());
    }

    @Override
    @Transactional
    public BoardDetailResponseDto deleteReview(UUID uuid, Long reviewId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Review review = reviewRepository.findById(reviewId).
                orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));
        if (!Objects.equals(user.getPk(), review.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        // 1. 댓글 좋아요 삭제
        reviewLikeRepository.deleteAllByReviewId(reviewId);
        // 3. 댓글 삭제
        reviewRepository.delete(review);
        Long boardId = review.getBoard().getBoardId();
        return buildBoardDetailResponse(user, boardId);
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