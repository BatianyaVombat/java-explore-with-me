package ru.practicum.category;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.category.dto.CategoryDto;
import ru.practicum.category.dto.CategoryMapper;
import ru.practicum.category.dto.NewCategoryRequest;
import ru.practicum.event.EventRepository;
import ru.practicum.exception.DataConsistencyException;
import ru.practicum.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRep;
    private final EventRepository eventRep;

    public CategoryDto getCategory(Long catId) {
        Category findedCategory = categoryRep.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id = " + catId + " не найдена"));

        return CategoryMapper.toResponse(findedCategory);
    }

    public List<CategoryDto> getCategories(int from, int size) {
        return categoryRep.findAll().stream()
                .skip(from)
                .limit(size)
                .map(CategoryMapper::toResponse)
                .toList();
    }

    public CategoryDto createCategory(NewCategoryRequest request) {
        if (categoryRep.existsByName(request.getName())) {
            throw new DataConsistencyException("Название категории должно быть уникальным");
        }

        Category newCategory = CategoryMapper.toEntity(request);

        return CategoryMapper.toResponse(categoryRep.save(newCategory));
    }

    public CategoryDto updateCategory(Long catId, NewCategoryRequest request) {
        Category oldcategory = categoryRep.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id = " + catId + " не найдена"));

        if (request.getName() == null) {
            return CategoryMapper.toResponse(oldcategory);
        }

        if (categoryRep.existsByNameAndIdNot(request.getName(), catId)) {
            throw new DataConsistencyException("Название категории должно быть уникальным");
        }

        oldcategory.setName(request.getName());
        return CategoryMapper.toResponse(categoryRep.save(oldcategory));
    }

    public void deleteCategory(Long catId) {
        Category deletedCategory = categoryRep.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id = " + catId + " не найдена"));

        if (eventRep.existsByCategoryId(catId)) {
            throw new DataConsistencyException("Нельзя удалить категорию, так как к ней привязаны мероприятия");
        }

        categoryRep.delete(deletedCategory);
    }
}
