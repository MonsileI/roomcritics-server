package com.cena.rcs.main.serviceImpl;

import com.cena.rcs.board.dto.BoardBulkResponseDto;
import com.cena.rcs.board.dto.BoardSingleResponseDto;
import com.cena.rcs.board.entity.Category;
import com.cena.rcs.board.repository.CategoryRepository;
import com.cena.rcs.main.dto.CategoryBulkResponseDto;
import com.cena.rcs.main.dto.CategorySingleResponseDto;
import com.cena.rcs.main.service.MainService;
import com.cena.rcs.user.entity.User;
import com.cena.rcs.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MainServiceImpl implements MainService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Override
    public CategoryBulkResponseDto getCategory(UUID uuid) {
        User user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        return buildCategoryBulkResponse();
    }


    private CategoryBulkResponseDto buildCategoryBulkResponse() {
        List<Category> categories = categoryRepository.findAll();

        List<CategorySingleResponseDto> categoryList = categories.stream()
                .map(category -> {
                    return toCategoryContentDto(category);
                })
                .toList();

        return CategoryBulkResponseDto.builder()
                .categoryList(categoryList)
                .build();
    }

    private CategorySingleResponseDto toCategoryContentDto(Category category) {
        return CategorySingleResponseDto.builder()
                .categoryId(category.getCategoryId())
                .categoryName(category.getName())
                .build();
    }
}