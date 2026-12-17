package com.csstudy.backend.service;

import com.csstudy.backend.entity.Category;
import com.csstudy.backend.exception.CookieErrorCode;
import com.csstudy.backend.exception.CookieException;
import com.csstudy.backend.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> findAll() {
        return categoryMapper.findAll();
    }

    public Category findBySlug(String slug) {
        return categoryMapper.findBySlug(slug)
                .orElseThrow(() -> new CookieException(CookieErrorCode.CATEGORY_NOT_FOUND));
    }

    public Category findById(Long id) {
        return categoryMapper.findById(id)
                .orElseThrow(() -> new CookieException(CookieErrorCode.CATEGORY_NOT_FOUND));
    }

    @Transactional
    public Category create(Category category) {
        return categoryMapper.save(category);
    }

    @Transactional
    public Category update(Long id, Category updated) {
        Category category = findById(id);
        category.setName(updated.getName());
        category.setSlug(updated.getSlug());
        category.setDescription(updated.getDescription());
        category.setDisplayOrder(updated.getDisplayOrder());
        category.setIconEmoji(updated.getIconEmoji());
        return categoryMapper.save(category);
    }

    @Transactional
    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }
}
