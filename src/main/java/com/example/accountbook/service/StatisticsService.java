package com.example.accountbook.service;

import com.example.accountbook.vo.CategoryStatisticsVO;
import com.example.accountbook.vo.DailyStatisticsVO;
import com.example.accountbook.vo.MonthlyStatisticsVO;
import java.util.List;

public interface StatisticsService {

    MonthlyStatisticsVO monthly(Long userId, Integer year, Integer month);

    List<CategoryStatisticsVO> category(Long userId, Integer year, Integer month);

    List<DailyStatisticsVO> trend(Long userId, Integer days);
}
