package com.example.market_hub.catalog.service;

import com.example.market_hub.catalog.dto.category.CategoryResponse;
import com.example.market_hub.catalog.dto.category.CreateCategoryRequest;
import com.example.market_hub.catalog.dto.category.UpdateCategoryRequest;
import com.example.market_hub.catalog.entity.Category;
import com.example.market_hub.catalog.mapper.CategoryMapper;
import com.example.market_hub.catalog.repository.CategoryRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final CategoryRepository categoryRepository;

    public CategoryResponse create(CreateCategoryRequest createCategoryRequest) {

        if(categoryRepository.existsByName(createCategoryRequest.name())) {
            throw new EntityExistsException(
                    String.format("Category variant with name %s already exists", createCategoryRequest.name())
            );
        }

        Category category = Category.builder()
                .name(createCategoryRequest.name())
                .build();

        if (createCategoryRequest.parentCategoryId() != null) {
            Category parentCategory = categoryRepository
                    .findById(createCategoryRequest.parentCategoryId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Parent category not found"
                    ));

            category.setCategory(parentCategory);
        }

        Category savedCategory = categoryRepository.save(category);
        log.info("Category with id {} created successfully", savedCategory.getId());
        return categoryMapper.toCategoryResponse(savedCategory);

    }

    public CategoryResponse update(Long categoryId, UpdateCategoryRequest updateCategoryRequest) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Category variant with id %d not found", categoryId)
                ));

        if(updateCategoryRequest.name() != null) {
            if(categoryRepository.existsByNameAndIdNot(updateCategoryRequest.name(), categoryId)) {
                throw new EntityExistsException("Category with this name already exists");
            }
            category.setName(updateCategoryRequest.name());
        }

        if(updateCategoryRequest.parentId() != null) {
            Category parentCategory = categoryRepository.findById(updateCategoryRequest.parentId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            String.format("Parent category with id %d not found", updateCategoryRequest.parentId())
                    ));

            if(category.getId().equals(parentCategory.getId())) {
               throw new IllegalArgumentException("Category cannot be its own parent");
            }
            category.setCategory(parentCategory);
        }

        Category updatedCategory = categoryRepository.save(category);
        log.info("Category with id {} updated successfully", updatedCategory.getId());
        return categoryMapper.toCategoryResponse(updatedCategory);
    }

    public void delete(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Category with id %d not found", categoryId)
                ));

        categoryRepository.delete(category);
        log.info("Category with id {} deleted successfully", categoryId);
    }

    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toCategoryResponse)
                .toList();
    }

    public CategoryResponse getById(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Category with id %d not found", categoryId)
                ));
        return categoryMapper.toCategoryResponse(category);
    }

}
