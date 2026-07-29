package com.eduportal.courseservice.service;

import com.eduportal.courseservice.dto.CategoryDto;
import com.eduportal.courseservice.dto.CreateCategoryRequest;
import com.eduportal.courseservice.entity.Category;
import com.eduportal.courseservice.exception.BadRequestException;
import com.eduportal.courseservice.exception.ResourceNotFoundException;
import com.eduportal.courseservice.repository.CategoryRepository;
import com.eduportal.courseservice.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;

    // @Cacheable: on first call, runs the method and stores result in cache under key "categories".
    // On subsequent calls, returns cached result WITHOUT hitting DB.
    // Cache key = "categories" (all categories list - single entry)
    @Cacheable("categories")
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(CategoryDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(CategoryDto::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    // @CacheEvict: after creating a category, invalidate the cached list so next call re-fetches from DB
    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    public CategoryDto createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new BadRequestException("Category already exists: " + request.name());
        }
        Category category = new Category(request.name(), request.description());
        return CategoryDto.fromEntity(categoryRepository.save(category));
    }

    @CacheEvict(value = "categories", allEntries = true)
    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
        if (courseRepository.countByCategoryId(id) > 0) {
            throw new BadRequestException("Cannot delete category: it has courses assigned to it");
        }
        categoryRepository.deleteById(id);
    }
}
