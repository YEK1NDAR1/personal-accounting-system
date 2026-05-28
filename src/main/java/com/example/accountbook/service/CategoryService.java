package com.example.accountbook.service;

import com.example.accountbook.common.BillType;
import com.example.accountbook.dto.CategoryRequest;
import com.example.accountbook.vo.CategoryVO;
import java.util.List;

public interface CategoryService {

    CategoryVO create(Long userId, CategoryRequest request);

    List<CategoryVO> list(Long userId, BillType type, Boolean includeDisabled);

    CategoryVO update(Long userId, Long id, CategoryRequest request);

    void delete(Long userId, Long id);
}
