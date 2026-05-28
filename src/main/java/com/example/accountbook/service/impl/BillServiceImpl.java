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
import com.example.accountbook.vo.BillVO;
import com.example.accountbook.vo.PageVO;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
    public BillVO create(Long userId, BillRequest request) {
        ensureCategoryMatches(userId, request);

        Bill bill = new Bill();
        fillBill(bill, userId, request);
        billMapper.insert(bill);
        return toVO(bill, loadCategoryMap(userId));
    }

    @Override
    public PageVO<BillVO> page(Long userId, BillQueryRequest request) {
        int pageNum = request.getPageNum() == null || request.getPageNum() < 1 ? 1 : request.getPageNum();
        int pageSize = request.getPageSize() == null || request.getPageSize() < 1 ? 10 : request.getPageSize();
        pageSize = Math.min(pageSize, 50);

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
        if (StringUtils.hasText(request.getPaymentMethod())) {
            wrapper.eq(Bill::getPaymentMethod, request.getPaymentMethod());
        }
        if (StringUtils.hasText(request.getTags())) {
            wrapper.like(Bill::getTags, request.getTags());
        }
        Page<Bill> page = billMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, Category> categoryMap = loadCategoryMap(userId);
        List<BillVO> records = page.getRecords().stream()
                .map(bill -> toVO(bill, categoryMap))
                .collect(Collectors.toList());
        return PageVO.from(page, records);
    }

    @Override
    public BillVO getDetail(Long userId, Long id) {
        return toVO(getOwnedBill(userId, id), loadCategoryMap(userId));
    }

    @Override
    public BillVO update(Long userId, Long id, BillRequest request) {
        Bill bill = getOwnedBill(userId, id);
        ensureCategoryMatches(userId, request);
        fillBill(bill, userId, request);
        billMapper.updateById(bill);
        return toVO(bill, loadCategoryMap(userId));
    }

    @Override
    public void delete(Long userId, Long id) {
        getOwnedBill(userId, id);
        billMapper.deleteById(id);
    }

    @Override
    public void batchDelete(Long userId, List<Long> ids) {
        for (Long id : ids) {
            getOwnedBill(userId, id);
        }
        billMapper.deleteBatchIds(ids);
    }

    private void fillBill(Bill bill, Long userId, BillRequest request) {
        bill.setUserId(userId);
        bill.setCategoryId(request.getCategoryId());
        bill.setAmount(request.getAmount());
        bill.setType(request.getType().name());
        bill.setRemark(request.getRemark());
        bill.setPaymentMethod(request.getPaymentMethod());
        bill.setTags(request.getTags());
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
                .eq(Category::getUserId, userId)
                .eq(Category::getEnabled, true));
        if (category == null) {
            throw new BizException("分类不存在");
        }
        if (!category.getType().equals(request.getType().name())) {
            throw new BizException("账单类型和分类类型不一致");
        }
    }

    private Map<Long, Category> loadCategoryMap(Long userId) {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, userId))
                .stream()
                .collect(Collectors.toMap(Category::getId, category -> category, (oldValue, newValue) -> oldValue));
    }

    private BillVO toVO(Bill bill, Map<Long, Category> categoryMap) {
        Category category = categoryMap.get(bill.getCategoryId());
        BillVO vo = new BillVO();
        vo.setId(bill.getId());
        vo.setCategoryId(bill.getCategoryId());
        vo.setCategoryName(category == null ? "未知分类" : category.getName());
        vo.setCategoryIcon(category == null ? "tag" : category.getIcon());
        vo.setCategoryColor(category == null ? "#667085" : category.getColor());
        vo.setAmount(bill.getAmount());
        vo.setType(bill.getType());
        vo.setRemark(bill.getRemark());
        vo.setPaymentMethod(bill.getPaymentMethod());
        vo.setTags(bill.getTags());
        vo.setBillTime(bill.getBillTime());
        vo.setCreateTime(bill.getCreateTime());
        vo.setUpdateTime(bill.getUpdateTime());
        return vo;
    }
}
