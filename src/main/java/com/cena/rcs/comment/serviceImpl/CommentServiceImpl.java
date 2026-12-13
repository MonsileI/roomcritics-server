package com.cena.rcs.comment.serviceImpl;

import com.cena.rcs.comment.dto.CommentBulkResponseDto;
import com.cena.rcs.comment.dto.CommentSingleResponseDto;
import com.cena.rcs.comment.dto.CommentUpdateRequestDto;
import com.cena.rcs.comment.dto.MakeCommentRequestDto;
import com.cena.rcs.comment.entity.Comment;
import com.cena.rcs.comment.entity.CommentLike;
import com.cena.rcs.comment.repository.CommentLikeRepository;
import com.cena.rcs.comment.repository.CommentRepository;
import com.cena.rcs.comment.service.CommentService;
import com.cena.rcs.review.entity.Review;
import com.cena.rcs.review.repository.ReviewRepository;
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
public class CommentServiceImpl implements CommentService {

    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final CommentLikeRepository commentLikeRepository;
    private final ReviewRepository reviewRepository;

    private static final int DEFAULT_PAGE_SIZE = 10;

    @Override
    public CommentBulkResponseDto getContents(UUID uuid, Long reviewId, Integer page, String sort) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        return buildCommentBulkResponse(user, reviewId, page, sort);
    }

    @Override
    @Transactional
    public CommentBulkResponseDto createComment(UUID uuid, MakeCommentRequestDto requestDto) {
        Review review = reviewRepository.findById(requestDto.getReviewId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Comment content = Comment.builder()
                .content(requestDto.getContent())
                .user(user)
                .review(review)
                .build();

        commentRepository.save(content);

        return buildCommentBulkResponse(user, requestDto.getReviewId(), 0, "latest");
    }

    @Override
    @Transactional
    public CommentBulkResponseDto likeComment(UUID uuid, Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Long deleted = commentLikeRepository.deleteByIdUserIdAndIdCommentId(user.getPk(), commentId);
        if (deleted == null || deleted == 0L) {
            CommentLike commentLike = CommentLike.builder()
                    .user(user)
                    .comment(comment)
                    .build();
            commentLikeRepository.save(commentLike);
        }
        return buildCommentBulkResponse(user, comment.getReview().getReviewId(), 0, "latest");
    }

    @Override
    @Transactional
    public CommentBulkResponseDto deleteComment(UUID uuid, Long commentId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));
        if (!Objects.equals(user.getPk(), comment.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }

        commentLikeRepository.deleteAllByCommentId(commentId);
        commentRepository.delete(comment);

        return buildCommentBulkResponse(user, comment.getReview().getReviewId(), 0, "latest");
    }

    @Override
    @Transactional
    public CommentBulkResponseDto updateContent(UUID uuid, CommentUpdateRequestDto requestDto) {
        Comment comment = commentRepository.findById(requestDto.getCommentId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 댓글입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!Objects.equals(user.getPk(), comment.getUser().getPk())) {
            throw new IllegalArgumentException("수정 권한이 없습니다.");
        }
        comment.updateContent(requestDto.getContent());

        return buildCommentBulkResponse(user, comment.getReview().getReviewId(), 0, "latest");
    }

    private CommentBulkResponseDto buildCommentBulkResponse(User user, Long reviewId, Integer page, String sort) {
        int safePage = Math.max(page != null ? page : 0, 0);

        Slice<Comment> commentSlice = fetchCommentSlice(reviewId, safePage, sort);
        List<Comment> comments = commentSlice.getContent();

        if (comments.isEmpty()) {
            return CommentBulkResponseDto.builder()
                    .commentList(List.of())
                    .hasNext(false)
                    .hasPrev(false)
                    .build();
        }

        List<Long> commentIds = comments.stream()
                .map(Comment::getCommentId)
                .toList();

        Map<Long, Long> likeCountMap = commentLikeRepository.countByCommentIds(commentIds).stream()
                .collect(Collectors.toMap(
                        CommentLikeRepository.CommentLikeCountProjection::getCommentId,
                        CommentLikeRepository.CommentLikeCountProjection::getLikeCount
                ));

        Set<Long> likedCommentIds = commentLikeRepository.findLikedCommentIdsByUserIdAndCommentIds(
                user.getPk(), commentIds
        );

        List<CommentSingleResponseDto> commentList = comments.stream()
                .map(comment -> {
                    Long id = comment.getCommentId();
                    long likeCount = likeCountMap.getOrDefault(id, 0L);
                    boolean likedByMe = likedCommentIds.contains(id);
                    return toCommentSingleDto(comment, likeCount, likedByMe);
                })
                .toList();

        return CommentBulkResponseDto.builder()
                .commentList(commentList)
                .hasNext(commentSlice.hasNext())
                .hasPrev(commentSlice.hasPrevious())
                .build();
    }

    private Slice<Comment> fetchCommentSlice(Long reviewId, int safePage, String sortType) {
        String normalizedSort = (sortType == null || sortType.isBlank()) ? "latest" : sortType;

        return switch (normalizedSort) {
            case "likes" -> {
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE);
                yield commentRepository.findSliceOrderByLikesWithUserByReviewId(reviewId, pageable);
            }
            default -> {
                Sort sort = Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("commentId")
                );
                Pageable pageable = PageRequest.of(safePage, DEFAULT_PAGE_SIZE, sort);
                yield commentRepository.findSliceWithUserByReviewId(reviewId, pageable);
            }
        };
    }

    private CommentSingleResponseDto toCommentSingleDto(Comment comment, long likeCount, Boolean likeByMe) {
        return CommentSingleResponseDto.builder()
                .commentId(comment.getCommentId())
                .nickname(comment.getUser().getNickName())
                .writeDate(comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null)
                .content(comment.getContent())
                .like(likeCount)
                .iLike(likeByMe)
                .build();
    }
}