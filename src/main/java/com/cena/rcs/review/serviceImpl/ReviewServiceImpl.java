package com.cena.rcs.review.serviceImpl;

import com.cena.rcs.board.dto.BoardDetailResponseDto;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.review.dto.*;
import com.cena.rcs.review.entity.Review;
import com.cena.rcs.review.entity.ReviewLike;
import com.cena.rcs.review.repository.ReviewLikeRepository;
import com.cena.rcs.review.repository.ReviewRepository;
import com.cena.rcs.review.service.ReviewService;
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
public class ReviewServiceImpl implements ReviewService {

    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository reviewLikeRepository;

    private static final int DEFAULT_PAGE_SIZE = 10;

    @Override
    public ReviewBulkResponseDto getContents(UUID uuid, Long boardId, Integer page, String sort) {
        Board board = boardRepository.findByBoardId(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildReviewBulkResponse(user, board.getBoardId(), page, sort);
    }

    @Override
    public ReviewDetailResponseDto getContentDetail(UUID uuid, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildReviewDetailResponse(user,reviewId);
    }

    @Override
    @Transactional
    public ReviewDetailResponseDto createReview(UUID uuid, MakeReviewRequestDto requestDto) {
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

        return buildReviewDetailResponse(user, content.getReviewId());
    }

    @Override
    @Transactional
    public ReviewDetailResponseDto likeReview(UUID uuid, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Long deleted = reviewLikeRepository.deleteByIdUserIdAndIdReviewId(user.getPk(), reviewId);
        if (deleted == null || deleted == 0L) {
            ReviewLike reviewLike = ReviewLike.builder()
                    .user(user)
                    .review(review)
                    .build();
            reviewLikeRepository.save(reviewLike);
        }
        return buildReviewDetailResponse(user, review.getReviewId());
    }

    @Override
    @Transactional
    public ReviewBulkResponseDto deleteReview(UUID uuid, Long reviewId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));
        if (!Objects.equals(user.getPk(), review.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }

        reviewLikeRepository.deleteAllByReviewId(reviewId);
        reviewRepository.delete(review);

        Long boardId = review.getBoard().getBoardId();
        return buildReviewBulkResponse(user, boardId, 0, "latest");
    }

    @Override
    @Transactional
    public ReviewDetailResponseDto updateContent(UUID uuid, ReviewUpdateRequestDto requestDto) {
        Review review = reviewRepository.findById(requestDto.getReviewId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!Objects.equals(user.getPk(), review.getUser().getPk())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        review.updateContent(requestDto.getShortContent(), requestDto.getLongContent());

        return buildReviewDetailResponse(user, review.getReviewId());
    }
    private ReviewDetailResponseDto buildReviewDetailResponse(User user, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        Long likeCountObj = reviewLikeRepository.countByIdReviewId(reviewId);
        Boolean likedObj = reviewLikeRepository.existsByIdUserIdAndIdReviewId(
                user.getPk(), reviewId
        );

        long likeCount = likeCountObj != null ? likeCountObj : 0L;
        boolean likedByMe = Boolean.TRUE.equals(likedObj);

        return toReviewDetailDto(review, likeCount, likedByMe);
    }
    private ReviewBulkResponseDto buildReviewBulkResponse(User user, Long boardId, Integer page, String sort) {
        int safePage = Math.max(page != null ? page : 0, 0);

        Slice<Review> reviewSlice = fetchReviewSlice(boardId, safePage, sort);
        List<Review> reviews = reviewSlice.getContent();

        if (reviews.isEmpty()) {
            return ReviewBulkResponseDto.builder()
                    .reviewList(List.of())
                    .hasNext(false)
                    .hasPrev(false)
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
                .hasNext(reviewSlice.hasNext())
                .hasPrev(reviewSlice.hasPrevious())
                .build();
    }

    private Slice<Review> fetchReviewSlice(Long boardId, int safePage, String sortType) {
        String normalizedSort = (sortType == null || sortType.isBlank()) ? "latest" : sortType;

        return switch (normalizedSort) {
            case "likes" -> {
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE);
                yield reviewRepository.findSliceOrderByLikesWithUserByBoardId(boardId, pageable);
            }
            default -> {
                Sort sort = Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("reviewId")
                );
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE, sort);
                yield reviewRepository.findSliceWithUserByBoardId(boardId, pageable);
            }
        };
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
    private ReviewDetailResponseDto toReviewDetailDto(Review review, long likeCount, Boolean likeByMe) {
        return ReviewDetailResponseDto.builder()
                .reviewId(review.getReviewId())
                .nickname(review.getUser().getNickName())
                .shortReview(review.getShortContent())
                .longReview(review.getLongContent())
                .writeDate(review.getCreatedAt())
                .like(likeCount)
                .iLike(likeByMe)
                .build();
    }
    private ReviewSingleResponseDto toReviewSingleDto(Review review, long likeCount, Boolean likeByMe) {
        return ReviewSingleResponseDto.builder()
                .reviewId(review.getReviewId())
                .shortReview(review.getShortContent())
                .like(likeCount)
                .iLike(likeByMe)
                .build();
    }
}