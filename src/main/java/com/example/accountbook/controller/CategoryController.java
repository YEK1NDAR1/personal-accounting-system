package com.example.accountbook.controller;

import com.example.accountbook.common.BillType;
import com.example.accountbook.common.Result;
import com.example.accountbook.dto.CategoryRequest;
import com.example.accountbook.entity.Category;
import com.example.accountbook.service.CategoryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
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
    public Result<Category> create(@RequestHeader("X-User-Id") Long userId,
                                   @Valid @RequestBody CategoryRequest request) {
        return Result.success(categoryService.create(userId, request));
    }

    @GetMapping
    public Result<List<Category>> list(@RequestHeader("X-User-Id") Long userId,
                                       @RequestParam(required = false) BillType type) {
        return Result.success(categoryService.list(userId, type));
    }

    @PutMapping("/{id}")
    public Result<Category> update(@RequestHeader("X-User-Id") Long userId,
                                   @PathVariable Long id,
                                   @Valid @RequestBody CategoryRequest request) {
        return Result.success(categoryService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestHeader("X-User-Id") Long userId,
                               @PathVariable Long id) {
        categoryService.delete(userId, id);
        return Result.success();
    }
}
