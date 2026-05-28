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
import com.example.accountbook.vo.CategoryVO;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final BillMapper billMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, BillMapper billMapper) {
        this.categoryMapper = categoryMapper;
        this.billMapper = billMapper;
    }

    @Override
    public CategoryVO create(Long userId, CategoryRequest request) {
        ensureNameAvailable(userId, request.getName(), request.getType(), null);

        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName());
        category.setType(request.getType().name());
        fillExtraFields(category, request);
        category.setSystemDefault(false);
        category.setEnabled(true);
        categoryMapper.insert(category);
        return toVO(category);
    }

    @Override
    public List<CategoryVO> list(Long userId, BillType type, Boolean includeDisabled) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreateTime);
        if (!Boolean.TRUE.equals(includeDisabled)) {
            wrapper.eq(Category::getEnabled, true);
        }
        if (type != null) {
            wrapper.eq(Category::getType, type.name());
        }
        return categoryMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryVO update(Long userId, Long id, CategoryRequest request) {
        Category category = getOwnedCategory(userId, id);
        ensureNameAvailable(userId, request.getName(), request.getType(), id);

        category.setName(request.getName());
        category.setType(request.getType().name());
        fillExtraFields(category, request);
        categoryMapper.updateById(category);
        return toVO(category);
    }

    @Override
    public void delete(Long userId, Long id) {
        Category category = getOwnedCategory(userId, id);
        Long billCount = billMapper.selectCount(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .eq(Bill::getCategoryId, id));
        if (billCount > 0) {
            category.setEnabled(false);
            categoryMapper.updateById(category);
            return;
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

    private void fillExtraFields(Category category, CategoryRequest request) {
        category.setIcon(StringUtils.hasText(request.getIcon()) ? request.getIcon() : "tag");
        category.setColor(StringUtils.hasText(request.getColor()) ? request.getColor() : "#146c63");
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    private CategoryVO toVO(Category category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setType(category.getType());
        vo.setIcon(category.getIcon());
        vo.setColor(category.getColor());
        vo.setSortOrder(category.getSortOrder());
        vo.setSystemDefault(category.getSystemDefault());
        vo.setEnabled(category.getEnabled());
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateTime(category.getUpdateTime());
        return vo;
    }
}
