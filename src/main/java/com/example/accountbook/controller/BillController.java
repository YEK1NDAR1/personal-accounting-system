package com.example.accountbook.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.common.Result;
import com.example.accountbook.dto.BillQueryRequest;
import com.example.accountbook.dto.BillRequest;
import com.example.accountbook.entity.Bill;
import com.example.accountbook.service.BillService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    @PostMapping
    public Result<Bill> create(@RequestHeader("X-User-Id") Long userId,
                               @Valid @RequestBody BillRequest request) {
        return Result.success(billService.create(userId, request));
    }

    @GetMapping
    public Result<Page<Bill>> page(@RequestHeader("X-User-Id") Long userId,
                                   @ModelAttribute BillQueryRequest request) {
        return Result.success(billService.page(userId, request));
    }

    @GetMapping("/{id}")
    public Result<Bill> detail(@RequestHeader("X-User-Id") Long userId,
                               @PathVariable Long id) {
        return Result.success(billService.getDetail(userId, id));
    }

    @PutMapping("/{id}")
    public Result<Bill> update(@RequestHeader("X-User-Id") Long userId,
                               @PathVariable Long id,
                               @Valid @RequestBody BillRequest request) {
        return Result.success(billService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestHeader("X-User-Id") Long userId,
                               @PathVariable Long id) {
        billService.delete(userId, id);
        return Result.success();
    }
}
