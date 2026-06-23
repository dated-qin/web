package com.lostfound.mapper;

import com.lostfound.entity.CategoryDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CategoryDictMapper {

    List<CategoryDict> findAll();

    CategoryDict findByName(@Param("categoryName") String categoryName);

    int insert(CategoryDict categoryDict);

    int deleteById(@Param("id") Integer id);
}
