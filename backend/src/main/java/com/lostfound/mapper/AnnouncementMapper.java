package com.lostfound.mapper;

import com.lostfound.entity.Announcement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    int insert(Announcement announcement);

    Announcement findById(@Param("id") Integer id);

    List<Announcement> findByStatus(@Param("status") Integer status,
                                     @Param("offset") int offset,
                                     @Param("size") int size);

    long countByStatus(@Param("status") Integer status);

    int update(Announcement announcement);

    int deleteById(@Param("id") Integer id);
}
