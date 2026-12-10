package com.cena.rcs.board.serviceImpl;

import com.cena.rcs.board.dto.*;
import com.cena.rcs.board.entity.*;
import com.cena.rcs.board.repository.*;
import com.cena.rcs.board.service.BoardService;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardServiceImpl implements BoardService {

    private final BoardRepository boardRepository;
    private final BoardLikeRepository boardLikeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final CommentRepository commentRepository;
    private final CommentLikeRepository commentLikeRepository;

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
    public BoardDetailResponseDto createComment(UUID uuid, MakeCommentRequestDto requestDto) {

        Board board = boardRepository.findByBoardId(requestDto.getBoardId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));


        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Comment content = Comment.builder()
                .content(requestDto.getContent())
                .user(user)
                .board(board)
                .build();

        commentRepository.save(content);

        return buildBoardDetailResponse(user, requestDto.getBoardId());
    }

    @Override
    @Transactional
    public BoardDetailResponseDto likeComment(UUID uuid, Long commentId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 댓글입니다."));

        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Long deleted =commentLikeRepository.deleteByIdUserIdAndIdCommentId(user.getPk(),commentId);
        //삭제가 되지 않는다면 저장
        if(deleted == null ||deleted==0L){

            CommentLike commentLike = CommentLike.builder()
                    .user(user)
                    .comment(comment)
                    .build();
            commentLikeRepository.save(commentLike);
        }
        return buildBoardDetailResponse(user, comment.getBoard().getBoardId());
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

        List<Comment> comments = commentRepository.findAllWithUserByBoardId(boardId);

        List<Long> commentIds = comments.stream()
                .map(Comment::getCommentId)
                .toList();

        Map<Long, Long> likeCountMap = commentLikeRepository.countByCommentIds(commentIds).stream()
                .collect(Collectors.toMap(
                        CommentLikeRepository.CommentLikeCountProjection::getCommentId,
                        CommentLikeRepository.CommentLikeCountProjection::getLikeCount
                ));

        Set<Long> likedBoardIds = commentLikeRepository.findLikedCommentIdsByUserIdAndCommentIds(
                user.getPk(), commentIds
        );

        List<CommentResponseDto> commentList = comments.stream()
                .map(comment -> {
                    Long commentId = comment.getCommentId();
                    Long likeCount = likeCountMap.getOrDefault(commentId, 0L);
                    Boolean likedByMe = likedBoardIds.contains(commentId);
                    return toBoardConmentDto(comment, likeCount, likedByMe);
                })
                .toList();

        return BoardDetailResponseDto.builder()
                .board(boardDto)
                .commentList(commentList)
                .build();
    }
    private CommentResponseDto toBoardConmentDto(Comment comment, long likeCount, Boolean likeByMe){
        return CommentResponseDto.builder()
                .commentId(comment.getCommentId())
                .nickname(comment.getUser().getNickName())
                .content(comment.getContent())
                .writeDate(comment.getCreatedAt() != null ? comment.getCreatedAt().toString() : null)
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