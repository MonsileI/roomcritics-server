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

    @Override
    public CommentBulkResponseDto getContents(UUID uuid, Long reviewId) {

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));


        return buildCommentBulkResponse(user, reviewId);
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

        return buildCommentBulkResponse(user, requestDto.getReviewId());
    }

    @Override
    @Transactional
    public CommentBulkResponseDto likeComment(UUID uuid, Long commentId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Long deleted = commentLikeRepository.deleteByIdUserIdAndIdCommentId(user.getPk(),commentId);
        //삭제가 되지 않는다면 저장
        if(deleted == null ||deleted==0L){

            CommentLike commentLike = CommentLike.builder()
                    .user(user)
                    .comment(comment)
                    .build();
            commentLikeRepository.save(commentLike);
        }
        return buildCommentBulkResponse(user, comment.getReview().getReviewId());
    }

    @Override
    @Transactional
    public CommentBulkResponseDto deleteComment(UUID uuid, Long commentId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Comment comment = commentRepository.findById(commentId).
                orElseThrow(() -> new IllegalArgumentException("존재하지 않는 리뷰입니다."));
        if (!Objects.equals(user.getPk(), comment.getUser().getPk())) {
            throw new IllegalArgumentException("삭제 권한이 없습니다.");
        }
        // 1. 댓글 좋아요 삭제
        commentLikeRepository.deleteAllByCommentId(commentId);
        // 3. 댓글 삭제
        commentRepository.delete(comment);
        return buildCommentBulkResponse(user, comment.getReview().getReviewId());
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

        return buildCommentBulkResponse(user, comment.getReview().getReviewId());
    }


    private CommentBulkResponseDto buildCommentBulkResponse(User user, Long reviewId) {
        List<Comment> comments = commentRepository.findAllWithUserByReviewId(reviewId);

        if (comments.isEmpty()) {
            return CommentBulkResponseDto.builder()
                    .commentList(List.of())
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

        Set<Long> likedReviewIds = commentLikeRepository.findLikedCommentIdsByUserIdAndCommentIds(
                user.getPk(), commentIds
        );

        List<CommentSingleResponseDto> commentList = comments.stream()
                .map(review -> {
                    Long id = review.getCommentId();
                    long likeCount = likeCountMap.getOrDefault(id, 0L);
                    boolean likedByMe = likedReviewIds.contains(id);
                    return toCommentSingleDto(review, likeCount, likedByMe);
                })
                .toList();

        return CommentBulkResponseDto.builder()
                .commentList(commentList)
                .build();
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