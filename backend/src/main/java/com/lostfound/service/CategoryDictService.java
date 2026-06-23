package com.lostfound.service;

import com.lostfound.entity.CategoryDict;

import java.util.List;

public interface CategoryDictService {

    List<CategoryDict> getAll();

    CategoryDict create(String categoryName, Integer sortOrder);

    void delete(Integer id);
}
