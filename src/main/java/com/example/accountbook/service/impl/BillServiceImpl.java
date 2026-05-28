package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.common.BizException;
import com.example.accountbook.dto.BillQueryRequest;
import com.example.accountbook.dto.BillRequest;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.service.BillService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class BillServiceImpl implements BillService {

    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    public BillServiceImpl(BillMapper billMapper, CategoryMapper categoryMapper) {
        this.billMapper = billMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Bill create(Long userId, BillRequest request) {
        ensureCategoryMatches(userId, request);

        Bill bill = new Bill();
        fillBill(bill, userId, request);
        billMapper.insert(bill);
        return bill;
    }

    @Override
    public Page<Bill> page(Long userId, BillQueryRequest request) {
        int pageNum = request.getPageNum() == null || request.getPageNum() < 1 ? 1 : request.getPageNum();
        int pageSize = request.getPageSize() == null || request.getPageSize() < 1 ? 10 : request.getPageSize();
        pageSize = Math.min(pageSize, 100);

        LambdaQueryWrapper<Bill> wrapper = new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .orderByDesc(Bill::getBillTime);
        if (request.getType() != null) {
            wrapper.eq(Bill::getType, request.getType().name());
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(Bill::getCategoryId, request.getCategoryId());
        }
        if (request.getStartTime() != null) {
            wrapper.ge(Bill::getBillTime, request.getStartTime());
        }
        if (request.getEndTime() != null) {
            wrapper.le(Bill::getBillTime, request.getEndTime());
        }
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Bill::getRemark, request.getKeyword());
        }
        return billMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public Bill getDetail(Long userId, Long id) {
        return getOwnedBill(userId, id);
    }

    @Override
    public Bill update(Long userId, Long id, BillRequest request) {
        Bill bill = getOwnedBill(userId, id);
        ensureCategoryMatches(userId, request);
        fillBill(bill, userId, request);
        billMapper.updateById(bill);
        return bill;
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedBill(userId, id);
        billMapper.deleteById(id);
    }

    private void fillBill(Bill bill, Long userId, BillRequest request) {
        bill.setUserId(userId);
        bill.setCategoryId(request.getCategoryId());
        bill.setAmount(request.getAmount());
        bill.setType(request.getType().name());
        bill.setRemark(request.getRemark());
        bill.setBillTime(request.getBillTime());
    }

    private Bill getOwnedBill(Long userId, Long id) {
        Bill bill = billMapper.selectOne(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getId, id)
                .eq(Bill::getUserId, userId));
        if (bill == null) {
            throw new BizException("账单不存在");
        }
        return bill;
    }

    private void ensureCategoryMatches(Long userId, BillRequest request) {
        Category category = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getId, request.getCategoryId())
                .eq(Category::getUserId, userId));
        if (category == null) {
            throw new BizException("分类不存在");
        }
        if (!category.getType().equals(request.getType().name())) {
            throw new BizException("账单类型和分类类型不一致");
        }
    }
}
