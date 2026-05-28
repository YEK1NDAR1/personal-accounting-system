package com.example.accountbook.service;

import com.example.accountbook.common.BillType;
import com.example.accountbook.dto.CategoryRequest;
import com.example.accountbook.entity.Category;
import java.util.List;

public interface CategoryService {

    Category create(Long userId, CategoryRequest request);

    List<Category> list(Long userId, BillType type);

    Category update(Long userId, Long id, CategoryRequest request);

    void delete(Long userId, Long id);
}
