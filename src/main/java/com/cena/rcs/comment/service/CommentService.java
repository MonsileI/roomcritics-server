package com.cena.rcs.comment.service;

import com.cena.rcs.comment.dto.CommentBulkResponseDto;
import com.cena.rcs.comment.dto.CommentUpdateRequestDto;
import com.cena.rcs.comment.dto.MakeCommentRequestDto;
import com.cena.rcs.review.dto.ReviewBulkResponseDto;

import java.util.UUID;

public interface CommentService {

    CommentBulkResponseDto getContents(UUID uuid, Long reviewId,Integer page,String sort);
    CommentBulkResponseDto createComment(UUID uuid, MakeCommentRequestDto requestDto);
    CommentBulkResponseDto likeComment(UUID uuid,Long commentId);

    CommentBulkResponseDto deleteComment(UUID uuid, Long commentId);

    CommentBulkResponseDto updateContent(UUID uuid, CommentUpdateRequestDto requestDto);
}