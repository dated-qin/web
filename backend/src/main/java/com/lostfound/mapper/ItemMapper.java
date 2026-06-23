package com.lostfound.mapper;

import com.lostfound.entity.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ItemMapper {

    int insert(Item item);

    Item findById(@Param("id") Integer id);

    List<Item> findByCondition(@Param("type") Integer type,
                               @Param("category") String category,
                               @Param("keyword") String keyword,
                               @Param("status") Integer status,
                               @Param("offset") int offset,
                               @Param("size") int size);

    long countByCondition(@Param("type") Integer type,
                          @Param("category") String category,
                          @Param("keyword") String keyword,
                          @Param("status") Integer status);

    List<Item> findByUserId(@Param("userId") Integer userId,
                            @Param("status") Integer status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long countByUserId(@Param("userId") Integer userId,
                       @Param("status") Integer status);

    int update(Item item);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int deleteById(@Param("id") Integer id);

    int countDuplicate(@Param("userId") Integer userId,
                       @Param("type") Integer type,
                       @Param("title") String title,
                       @Param("category") String category);

    int expireItems(@Param("days") int days);

    int rejectClaimsByExpiredItems(@Param("days") int days);
}
