package com.lostfound.service.impl;

import com.lostfound.entity.CategoryDict;
import com.lostfound.exception.BusinessException;
import com.lostfound.mapper.CategoryDictMapper;
import com.lostfound.service.CategoryDictService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryDictServiceImpl implements CategoryDictService {

    private final CategoryDictMapper categoryDictMapper;

    public CategoryDictServiceImpl(CategoryDictMapper categoryDictMapper) {
        this.categoryDictMapper = categoryDictMapper;
    }

    @Override
    public List<CategoryDict> getAll() {
        return categoryDictMapper.findAll();
    }

    @Override
    public CategoryDict create(String categoryName, Integer sortOrder) {
        // 校验名称不重复
        CategoryDict existing = categoryDictMapper.findByName(categoryName);
        if (existing != null) {
            throw new BusinessException("类别名称已存在");
        }
        CategoryDict category = new CategoryDict();
        category.setCategoryName(categoryName);
        category.setSortOrder(sortOrder != null ? sortOrder : 0);
        categoryDictMapper.insert(category);
        return category;
    }

    @Override
    public void delete(Integer id) {
        // 弱关联：删除类别不影响已有物品的 category 字段值
        categoryDictMapper.deleteById(id);
    }
}
