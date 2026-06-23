package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.Result;
import com.lostfound.dto.*;
import com.lostfound.entity.User;
import com.lostfound.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginDTO dto) {
        LoginResponse resp = userService.login(dto);
        return Result.success(resp);
    }

    @GetMapping("/info")
    public Result<User> getInfo(@RequestAttribute("userId") Integer userId) {
        User user = userService.getUserInfo(userId);
        return Result.success(user);
    }

    @PutMapping("/info")
    public Result<?> updateInfo(@RequestAttribute("userId") Integer userId,
                                @Valid @RequestBody UpdateInfoDTO dto) {
        userService.updateInfo(userId, dto);
        return Result.success();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@RequestAttribute("userId") Integer userId,
                                    @Valid @RequestBody PasswordDTO dto) {
        userService.updatePassword(userId, dto);
        return Result.success();
    }

    @AdminRequired
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }
}
