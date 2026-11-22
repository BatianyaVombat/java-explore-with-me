package ru.practicum.category.dto;

import lombok.experimental.UtilityClass;
import ru.practicum.category.Category;

@UtilityClass
public class CategoryMapper {
    public Category toEntity(NewCategoryRequest dto) {
        return Category.builder()
                .name(dto.getName())
                .build();
    }

    public CategoryDto toResponse(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }
}
