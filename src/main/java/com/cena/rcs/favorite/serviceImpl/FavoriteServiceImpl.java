package com.cena.rcs.favorite.serviceImpl;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.board.entity.Category;
import com.cena.rcs.board.repository.BoardLikeRepository;
import com.cena.rcs.board.repository.BoardRepository;
import com.cena.rcs.board.repository.CategoryRepository;
import com.cena.rcs.favorite.dto.FavoriteBulkResponseDto;
import com.cena.rcs.favorite.dto.FavoriteRankingBulkResponseDto;
import com.cena.rcs.favorite.dto.FavoriteSingleResponseDto;
import com.cena.rcs.favorite.dto.MakeFavoriteRequestDto;
import com.cena.rcs.favorite.entity.Favorite;
import com.cena.rcs.favorite.repository.FavoriteRepository;
import com.cena.rcs.favorite.service.FavoriteService;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final BoardRepository boardRepository;
    private final CategoryRepository categoryRepository;
    private final BoardLikeRepository boardLikeRepository;

    @Override
    public FavoriteRankingBulkResponseDto getFavoriteRanking(UUID uuid) {
        userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        List<FavoriteRepository.FavoriteRankingProjection> rows =
                favoriteRepository.findRankingGroupedByCategory();

        if (rows.isEmpty()) {
            return FavoriteRankingBulkResponseDto.builder()
                    .favoriteList(List.of())
                    .build();
        }

        List<Long> boardIds = rows.stream()
                .map(FavoriteRepository.FavoriteRankingProjection::getBoardId)
                .distinct()
                .toList();

        Map<Long, Board> boardMap = boardRepository.findAllById(boardIds).stream()
                .collect(Collectors.toMap(Board::getBoardId, Function.identity()));

        Map<Long, List<FavoriteRepository.FavoriteRankingProjection>> groupedByCategoryId = rows.stream()
                .collect(Collectors.groupingBy(
                        FavoriteRepository.FavoriteRankingProjection::getCategoryId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<FavoriteBulkResponseDto> favoriteList = groupedByCategoryId.entrySet().stream()
                .map(entry -> {
                    Long categoryId = entry.getKey();
                    List<FavoriteRepository.FavoriteRankingProjection> categoryRows = entry.getValue();
                    String categoryName = categoryRows.get(0).getCategoryName();

                    List<FavoriteSingleResponseDto> boardList = categoryRows.stream()
                            .map(row -> {
                                Board board = boardMap.get(row.getBoardId());
                                if (board == null) {
                                    return null;
                                }
                                return toFavoriteSingleDto(board, row.getPickCount());
                            })
                            .filter(Objects::nonNull)
                            .toList();

                    return FavoriteBulkResponseDto.builder()
                            .categoryId(categoryId)
                            .name(categoryName)
                            .boardList(boardList)
                            .build();
                })
                .toList();

        return FavoriteRankingBulkResponseDto.builder()
                .favoriteList(favoriteList)
                .build();
    }

    @Override
    @Transactional
    public FavoriteBulkResponseDto putFavoriteContent(UUID uuid, Long boardId) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        Board board = boardRepository.findByBoardId(boardId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시물입니다."));
        Category category = categoryRepository.findById(board.getCategory().getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다."));

        Favorite favorite = Favorite.builder()
                .board(board)
                .user(user)
                .category(category)
                .build();
        favoriteRepository.saveAndFlush(favorite);

        List<FavoriteRepository.FavoriteRankingProjection> singleList =
                favoriteRepository.findRankingGroupedByCategory();

        List<Long> boardIds = singleList.stream()
                .map(FavoriteRepository.FavoriteRankingProjection::getBoardId)
                .distinct()
                .toList();

        Map<Long, Board> boardMap = boardRepository.findAllById(boardIds).stream()
                .collect(Collectors.toMap(Board::getBoardId, Function.identity()));

        List<FavoriteSingleResponseDto> boardList = singleList.stream()
                .map(row -> {
                    Board targetBoard = boardMap.get(row.getBoardId());
                    if (targetBoard == null) {
                        return null;
                    }
                    return toFavoriteSingleDto(targetBoard, row.getPickCount());
                })
                .filter(Objects::nonNull)
                .toList();

        return FavoriteBulkResponseDto.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .boardList(boardList)
                .build();
    }

    @Override
    public FavoriteBulkResponseDto makeFavoriteWorldCup(UUID uuid, MakeFavoriteRequestDto requestDto) {
        userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 카테고리입니다."));

        int limitCount = resolveTournamentSize(requestDto.getTournamentNumber());
        long orderType = requestDto.getFavoriteOrder() != null ? requestDto.getFavoriteOrder() : 0L;

        List<Board> targetBoards = fetchBoardsByOrder(category.getCategoryId(), orderType, limitCount);
        List<FavoriteSingleResponseDto> boardList = toFavoriteSingleDtoList(targetBoards);

        return FavoriteBulkResponseDto.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .boardList(boardList)
                .build();
    }

    private List<FavoriteSingleResponseDto> toFavoriteSingleDtoList(List<Board> boards) {
        if (boards == null || boards.isEmpty()) {
            return List.of();
        }
        return boards.stream()
                .filter(Objects::nonNull)
                .map(board -> toFavoriteSingleDto(board, 0L))
                .toList();
    }

    private List<Board> fetchBoardsByOrder(Long categoryId, long orderType, int limitCount) {
        Pageable pageable = PageRequest.of(0, limitCount);
        if (orderType == 1L) {
            return favoriteRepository.findBoardsOrderByLikeCount(categoryId, pageable).stream()
                    .map(FavoriteRepository.FavoriteBoardCountProjection::getBoard)
                    .toList();
        }
        if (orderType == 2L) {
            return favoriteRepository.findBoardsOrderByCommentCount(categoryId, pageable);
        }
        if (orderType == 3L) {
            return favoriteRepository.findBoardsOrderByLatest(categoryId, pageable);
        }

        List<Board> boards = new ArrayList<>(favoriteRepository.findBoardsByCategoryId(categoryId));
        Collections.shuffle(boards);
        return boards.stream()
                .limit(limitCount)
                .toList();
    }

    private FavoriteSingleResponseDto toFavoriteSingleDto(Board board, Long pickCount) {
        Long like = boardLikeRepository.countByIdBoardId(board.getBoardId());

        return FavoriteSingleResponseDto.builder()
                .boardId(board.getBoardId())
                .title(board.getTitle())
                .content(board.getContents())
                .picture(board.getPicture())
                .pickCount(pickCount != null ? pickCount : 0L)
                .like(like != null ? like : 0L)
                .build();
    }

    private int resolveTournamentSize(Long tournamentNumber) {
        int[] size = {16, 8, 16, 32, 64};
        if (tournamentNumber == null || tournamentNumber < 0 || tournamentNumber >= size.length) {
            tournamentNumber = 0L;
        }
        return size[tournamentNumber.intValue()];
    }
}