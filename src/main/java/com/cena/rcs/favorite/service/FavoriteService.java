package com.cena.rcs.favorite.service;

import com.cena.rcs.favorite.dto.FavoriteBulkResponseDto;
import com.cena.rcs.favorite.dto.FavoriteRankingBulkResponseDto;
import com.cena.rcs.favorite.dto.MakeFavoriteRequestDto;

import java.util.UUID;

public interface FavoriteService {
    FavoriteRankingBulkResponseDto getFavoriteRanking(UUID uuid);
    FavoriteBulkResponseDto putFavoriteContent(UUID uuid, Long boardId);

    FavoriteBulkResponseDto makeFavoriteWorldCup(UUID uuid, MakeFavoriteRequestDto requestDto);
}