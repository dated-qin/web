package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.Result;
import com.lostfound.dto.CategoryCreateDTO;
import com.lostfound.entity.CategoryDict;
import com.lostfound.service.CategoryDictService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

    private final CategoryDictService categoryDictService;

    public CategoryController(CategoryDictService categoryDictService) {
        this.categoryDictService = categoryDictService;
    }

    /**
     * 获取所有类别（登录即可，按 sort_order 排序）
     */
    @GetMapping("/category")
    public Result<List<CategoryDict>> getAll() {
        List<CategoryDict> categories = categoryDictService.getAll();
        return Result.success(categories);
    }

    /**
     * 新增类别（管理员），校验名称不重复
     */
    @AdminRequired
    @PostMapping("/category")
    public Result<CategoryDict> create(@Valid @RequestBody CategoryCreateDTO dto) {
        CategoryDict category = categoryDictService.create(dto.getCategoryName(), dto.getSortOrder());
        return Result.success(category);
    }

    /**
     * 删除类别（管理员），弱关联：已有物品的 category 字段不受影响
     */
    @AdminRequired
    @DeleteMapping("/category/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        categoryDictService.delete(id);
        return Result.success();
    }
}
