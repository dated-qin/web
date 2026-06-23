package com.lostfound.service;

import com.lostfound.dto.*;
import com.lostfound.entity.User;

public interface UserService {
    void register(RegisterDTO dto);
    LoginResponse login(LoginDTO dto);
    User getUserInfo(Integer userId);
    void updateInfo(Integer userId, UpdateInfoDTO dto);
    void updatePassword(Integer userId, PasswordDTO dto);
    User getUserById(Integer id);
}
