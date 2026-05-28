package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.security.AuthContext;
import com.example.accountbook.service.StatisticsService;
import com.example.accountbook.vo.CategoryStatisticsVO;
import com.example.accountbook.vo.DailyStatisticsVO;
import com.example.accountbook.vo.MonthlyStatisticsVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/monthly")
    public Result<MonthlyStatisticsVO> monthly(@RequestParam(required = false) Integer year,
                                               @RequestParam(required = false) Integer month) {
        return Result.success(statisticsService.monthly(AuthContext.getUserId(), year, month));
    }

    @GetMapping("/category")
    public Result<List<CategoryStatisticsVO>> category(@RequestParam(required = false) Integer year,
                                                       @RequestParam(required = false) Integer month) {
        return Result.success(statisticsService.category(AuthContext.getUserId(), year, month));
    }

    @GetMapping("/trend")
    public Result<List<DailyStatisticsVO>> trend(@RequestParam(required = false) Integer days) {
        return Result.success(statisticsService.trend(AuthContext.getUserId(), days));
    }
}
