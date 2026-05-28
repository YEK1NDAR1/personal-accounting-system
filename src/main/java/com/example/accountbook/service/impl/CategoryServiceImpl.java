package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accountbook.common.BillType;
import com.example.accountbook.common.BizException;
import com.example.accountbook.dto.CategoryRequest;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.service.CategoryService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final BillMapper billMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, BillMapper billMapper) {
        this.categoryMapper = categoryMapper;
        this.billMapper = billMapper;
    }

    @Override
    public Category create(Long userId, CategoryRequest request) {
        ensureNameAvailable(userId, request.getName(), request.getType(), null);

        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName());
        category.setType(request.getType().name());
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public List<Category> list(Long userId, BillType type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByDesc(Category::getCreateTime);
        if (type != null) {
            wrapper.eq(Category::getType, type.name());
        }
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public Category update(Long userId, Long id, CategoryRequest request) {
        Category category = getOwnedCategory(userId, id);
        ensureNameAvailable(userId, request.getName(), request.getType(), id);

        category.setName(request.getName());
        category.setType(request.getType().name());
        categoryMapper.updateById(category);
        return category;
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedCategory(userId, id);
        Long billCount = billMapper.selectCount(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .eq(Bill::getCategoryId, id));
        if (billCount > 0) {
            throw new BizException("该分类下已有账单，不能删除");
        }
        categoryMapper.deleteById(id);
    }

    private Category getOwnedCategory(Long userId, Long id) {
        Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, id)
                .eq(Category::getUserId, userId));
        if (category == null) {
            throw new BizException("分类不存在");
        }
        return category;
    }

    private void ensureNameAvailable(Long userId, String name, BillType type, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .eq(Category::getName, name)
                .eq(Category::getType, type.name());
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        if (categoryMapper.selectCount(wrapper) > 0) {
            throw new BizException("分类名称已存在");
        }
    }
}
