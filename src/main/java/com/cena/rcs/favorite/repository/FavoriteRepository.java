package com.cena.rcs.favorite.repository;

import com.cena.rcs.board.entity.Board;
import com.cena.rcs.board.entity.Category;
import com.cena.rcs.favorite.entity.Favorite;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    interface FavoriteRankingProjection {
        Long getCategoryId();
        String getCategoryName();
        Long getBoardId();
        Long getPickCount();
    }
    @Query("""
        select c.categoryId as categoryId,
               c.name as categoryName,
               b.boardId as boardId,
               count(b.boardId) as pickCount
        from Favorite f
        join f.category c
        join f.board b
        group by c.categoryId, c.name, b.boardId
        order by c.categoryId asc, count(b.boardId) desc, b.boardId asc
        """)
    List<FavoriteRankingProjection> findRankingGroupedByCategory();

    public interface FavoriteBoardCountProjection {
        Board getBoard();
        Long getLikeCount();
    }

    @Query("""
        select f.board as board,
               count(bl) as likeCount
        from Favorite f
        join f.board b
        left join BoardLike bl on bl.board = b
        where f.category.categoryId = :categoryId
        group by b
        order by count(bl) desc, b.boardId desc
        """)
    List<FavoriteBoardCountProjection> findBoardsOrderByLikeCount(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
        select f.board as board
        from Favorite f
        join f.board b
        left join Comment c on c.review.board = b
        where f.category.categoryId = :categoryId
        group by b
        order by count(c) desc, b.boardId desc
        """)
    List<Board> findBoardsOrderByCommentCount(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
        select f.board
        from Favorite f
        join f.board b
        where f.category.categoryId = :categoryId
        order by b.createdAt desc, b.boardId desc
        """)
    List<Board> findBoardsOrderByLatest(
            @Param("categoryId") Long categoryId,
            Pageable pageable
    );

    @Query("""
        select f.board
        from Favorite f
        where f.category.categoryId = :categoryId
        """)
    List<Board> findBoardsByCategoryId(@Param("categoryId") Long categoryId);
}