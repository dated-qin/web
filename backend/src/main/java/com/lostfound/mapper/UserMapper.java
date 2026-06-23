package com.lostfound.mapper;

import com.lostfound.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Integer id);

    int insert(User user);

    int updateInfo(User user);

    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    List<User> findByKeyword(@Param("keyword") String keyword);
}
