package com.cena.rcs.review.serviceImpl;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.review.dto.MakeReviewRequestDto;
import com.cena.rcs.review.dto.ReviewBulkResponseDto;
import com.cena.rcs.review.dto.ReviewSingleResponseDto;
import com.cena.rcs.review.dto.ReviewUpdateRequestDto;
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
    public ReviewBulkResponseDto getContens(UUID uuid, Long boardId) {
        Board board = boardRepository.findByBoardId(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));


        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildReviewBulkResponse(user, boardId);
    }

    @Override
    @Transactional
    public ReviewSingleResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto) {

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

        return buildReviewSingleResponse(user, content.getReviewId());
    }

    @Override
    @Transactional
    public ReviewSingleResponseDto likeReview(UUID uuid, Long reviewId) {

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
        return buildReviewSingleResponse(user, review.getReviewId());
    }

    @Override
    @Transactional
    public ReviewBulkResponseDto deleteReview(UUID uuid, Long reviewId) {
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
        return buildReviewBulkResponse(user, boardId);
    }

    @Override
    @Transactional
    public ReviewSingleResponseDto updateContent(UUID uuid, ReviewUpdateRequestDto requestDto) {
        Review review = reviewRepository.findById(requestDto.getReviewId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!Objects.equals(user.getPk(), review.getUser().getPk())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        review.updateContent(requestDto.getShortContent(), requestDto.getLongContent());

        return buildReviewSingleResponse(user, requestDto.getReviewId());
    }


    private ReviewBulkResponseDto buildReviewBulkResponse(User user, Long boardId) {
        List<Review> reviews = reviewRepository.findAllWithUserByBoardId(boardId);

        if (reviews.isEmpty()) {
            return ReviewBulkResponseDto.builder()
                    .reviewList(List.of())
                    .build();
        }

        List<Long> reviewIds = reviews.stream()
                .map(Review::getReviewId)
                .toList();

        Map<Long, Long> likeCountMap = reviewLikeRepository.countByReviewIds(reviewIds).stream()
                .collect(Collectors.toMap(
                        ReviewLikeRepository.ReviewLikeCountProjection::getReviewId,
                        ReviewLikeRepository.ReviewLikeCountProjection::getLikeCount
                ));

        Set<Long> likedReviewIds = reviewLikeRepository.findLikedReviewIdsByUserIdAndReviewIds(
                user.getPk(), reviewIds
        );

        List<ReviewSingleResponseDto> reviewList = reviews.stream()
                .map(review -> {
                    Long id = review.getReviewId();
                    long likeCount = likeCountMap.getOrDefault(id, 0L);
                    boolean likedByMe = likedReviewIds.contains(id);
                    return toReviewSingleDto(review, likeCount, likedByMe);
                })
                .toList();

        return ReviewBulkResponseDto.builder()
                .reviewList(reviewList)
                .build();
    }

    private ReviewSingleResponseDto buildReviewSingleResponse(User user, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        Long likeCountObj = reviewLikeRepository.countByIdReviewId(reviewId);
        Boolean likedObj = reviewLikeRepository.existsByIdUserIdAndIdReviewId(
                user.getPk(), reviewId
        );

        long likeCount = likeCountObj != null ? likeCountObj : 0L;
        boolean likedByMe = Boolean.TRUE.equals(likedObj);

        return toReviewSingleDto(review, likeCount, likedByMe);
    }

    private ReviewSingleResponseDto toReviewSingleDto(Review review, long likeCount, Boolean likeByMe) {
        return ReviewSingleResponseDto.builder()
                .reviewId(review.getReviewId())
                .nickname(review.getUser().getNickName())
                .longReview(review.getLongContent())
                .shortReview(review.getShortContent())
                .writeDate(review.getCreatedAt() != null ? review.getCreatedAt().toString() : null)
                .like(likeCount)
                .iLike(likeByMe)
                .build();
    }

}