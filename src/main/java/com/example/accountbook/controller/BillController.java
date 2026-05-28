package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.dto.BatchDeleteRequest;
import com.example.accountbook.dto.BillQueryRequest;
import com.example.accountbook.dto.BillRequest;
import com.example.accountbook.security.AuthContext;
import com.example.accountbook.service.BillService;
import com.example.accountbook.vo.BillVO;
import com.example.accountbook.vo.PageVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    public Result<BillVO> create(@Valid @RequestBody BillRequest request) {
        return Result.success(billService.create(AuthContext.getUserId(), request));
    }

    @GetMapping
    public Result<PageVO<BillVO>> page(@ModelAttribute BillQueryRequest request) {
        return Result.success(billService.page(AuthContext.getUserId(), request));
    }

    @GetMapping("/{id}")
    public Result<BillVO> detail(@PathVariable Long id) {
        return Result.success(billService.getDetail(AuthContext.getUserId(), id));
    }

    @PutMapping("/{id}")
    public Result<BillVO> update(@PathVariable Long id,
                                 @Valid @RequestBody BillRequest request) {
        return Result.success(billService.update(AuthContext.getUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        billService.delete(AuthContext.getUserId(), id);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> batchDelete(@Valid @RequestBody BatchDeleteRequest request) {
        billService.batchDelete(AuthContext.getUserId(), request.getIds());
        return Result.success();
    }
}
