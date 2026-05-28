package com.example.accountbook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.accountbook.common.BillType;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.entity.Category;
import com.example.accountbook.mapper.BillMapper;
import com.example.accountbook.mapper.CategoryMapper;
import com.example.accountbook.service.StatisticsService;
import com.example.accountbook.vo.CategoryStatisticsVO;
import com.example.accountbook.vo.DailyStatisticsVO;
import com.example.accountbook.vo.MonthlyStatisticsVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private final BillMapper billMapper;
    private final CategoryMapper categoryMapper;

    public StatisticsServiceImpl(BillMapper billMapper, CategoryMapper categoryMapper) {
        this.billMapper = billMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public MonthlyStatisticsVO monthly(Long userId, Integer year, Integer month) {
        TimeRange range = resolveMonthRange(year, month);
        List<Bill> bills = billMapper.selectList(monthlyWrapper(userId, range));

        BigDecimal incomeTotal = BigDecimal.ZERO;
        BigDecimal expenseTotal = BigDecimal.ZERO;
        for (Bill bill : bills) {
            if (BillType.income.name().equals(bill.getType())) {
                incomeTotal = incomeTotal.add(bill.getAmount());
            } else if (BillType.expense.name().equals(bill.getType())) {
                expenseTotal = expenseTotal.add(bill.getAmount());
            }
        }
        return new MonthlyStatisticsVO(incomeTotal, expenseTotal, incomeTotal.subtract(expenseTotal));
    }

    @Override
    public List<CategoryStatisticsVO> category(Long userId, Integer year, Integer month) {
        TimeRange range = resolveMonthRange(year, month);
        List<Bill> bills = billMapper.selectList(monthlyWrapper(userId, range)
                .eq(Bill::getType, BillType.expense.name()));
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId));

        Map<Long, String> categoryNameMap = new LinkedHashMap<>();
        for (Category category : categories) {
            categoryNameMap.put(category.getId(), category.getName());
        }

        Map<Long, BigDecimal> amountMap = new LinkedHashMap<>();
        for (Bill bill : bills) {
            amountMap.merge(bill.getCategoryId(), bill.getAmount(), BigDecimal::add);
        }

        List<CategoryStatisticsVO> result = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : amountMap.entrySet()) {
            result.add(new CategoryStatisticsVO(
                    entry.getKey(),
                    categoryNameMap.getOrDefault(entry.getKey(), "未知分类"),
                    entry.getValue()
            ));
        }
        return result;
    }

    @Override
    public List<DailyStatisticsVO> trend(Long userId, Integer days) {
        int targetDays = days == null || days < 1 ? 7 : Math.min(days, 30);
        LocalDate startDate = LocalDate.now().minusDays(targetDays - 1L);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();
        List<Bill> bills = billMapper.selectList(new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .ge(Bill::getBillTime, start)
                .lt(Bill::getBillTime, end));

        Map<LocalDate, DailyBucket> bucketMap = new TreeMap<>();
        for (int i = 0; i < targetDays; i++) {
            bucketMap.put(startDate.plusDays(i), new DailyBucket());
        }
        for (Bill bill : bills) {
            LocalDate date = bill.getBillTime().toLocalDate();
            DailyBucket bucket = bucketMap.computeIfAbsent(date, key -> new DailyBucket());
            if (BillType.income.name().equals(bill.getType())) {
                bucket.income = bucket.income.add(bill.getAmount());
            } else if (BillType.expense.name().equals(bill.getType())) {
                bucket.expense = bucket.expense.add(bill.getAmount());
            }
        }

        List<DailyStatisticsVO> result = new ArrayList<>();
        for (Map.Entry<LocalDate, DailyBucket> entry : bucketMap.entrySet()) {
            DailyBucket bucket = entry.getValue();
            result.add(new DailyStatisticsVO(entry.getKey(), bucket.income, bucket.expense, bucket.income.subtract(bucket.expense)));
        }
        return result;
    }

    private LambdaQueryWrapper<Bill> monthlyWrapper(Long userId, TimeRange range) {
        return new LambdaQueryWrapper<Bill>()
                .eq(Bill::getUserId, userId)
                .ge(Bill::getBillTime, range.start())
                .lt(Bill::getBillTime, range.end());
    }

    private TimeRange resolveMonthRange(Integer year, Integer month) {
        LocalDate now = LocalDate.now();
        int targetYear = year == null ? now.getYear() : year;
        int targetMonth = month == null ? now.getMonthValue() : month;
        LocalDate startDate = LocalDate.of(targetYear, targetMonth, 1);
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = startDate.plusMonths(1).atStartOfDay();
        return new TimeRange(start, end);
    }

    private record TimeRange(LocalDateTime start, LocalDateTime end) {
    }

    private static class DailyBucket {
        private BigDecimal income = BigDecimal.ZERO;
        private BigDecimal expense = BigDecimal.ZERO;
    }
}
