package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.PageResult;
import com.lostfound.common.Result;
import com.lostfound.entity.User;
import com.lostfound.exception.BusinessException;
import com.lostfound.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@AdminRequired  // 类级别：所有方法均需管理员权限
public class AdminController {

    private final UserMapper userMapper;

    public AdminController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 用户列表（管理员），手写XML条件查询
     */
    @GetMapping("/admin/users")
    public Result<Map<String, Object>> userList(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String keyword) {
        List<User> allUsers = userMapper.findByKeyword(keyword);
        int total = allUsers.size();

        // 手动分页
        int offset = (page - 1) * size;
        int end = Math.min(offset + size, total);
        List<User> pageUsers = offset < total ? allUsers.subList(offset, end) : List.of();

        // 脱敏：清除密码字段
        pageUsers.forEach(u -> u.setPassword(null));

        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("records", pageUsers);
        return Result.success(data);
    }

    /**
     * 禁用/启用用户（管理员），含自我保护
     */
    @PutMapping("/admin/users/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Integer id,
                                       @RequestAttribute("userId") Integer adminId,
                                       @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("无效的状态值");
        }
        // 管理员自我保护：不能禁用自己的账号（§6.3）
        if (id.equals(adminId)) {
            throw new BusinessException("不能禁用自己的账号");
        }

        User user = userMapper.findById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        userMapper.updateStatus(id, status);
        return Result.success();
    }
}
