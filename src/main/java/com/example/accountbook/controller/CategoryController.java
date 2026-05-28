package com.example.accountbook.controller;

import com.example.accountbook.common.BillType;
import com.example.accountbook.common.Result;
import com.example.accountbook.dto.CategoryRequest;
import com.example.accountbook.security.AuthContext;
import com.example.accountbook.service.CategoryService;
import com.example.accountbook.vo.CategoryVO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public Result<CategoryVO> create(@Valid @RequestBody CategoryRequest request) {
        return Result.success(categoryService.create(AuthContext.getUserId(), request));
    }

    @GetMapping
    public Result<List<CategoryVO>> list(@RequestParam(required = false) BillType type,
                                         @RequestParam(required = false) Boolean includeDisabled) {
        return Result.success(categoryService.list(AuthContext.getUserId(), type, includeDisabled));
    }

    @PutMapping("/{id}")
    public Result<CategoryVO> update(@PathVariable Long id,
                                     @Valid @RequestBody CategoryRequest request) {
        return Result.success(categoryService.update(AuthContext.getUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(AuthContext.getUserId(), id);
        return Result.success();
    }
}
