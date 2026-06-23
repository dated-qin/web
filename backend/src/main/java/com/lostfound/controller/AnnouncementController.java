package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.PageResult;
import com.lostfound.common.Result;
import com.lostfound.dto.AnnouncementCreateDTO;
import com.lostfound.dto.AnnouncementUpdateDTO;
import com.lostfound.entity.Announcement;
import com.lostfound.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    /**
     * 公告列表（按时间倒序）
     * 普通用户仅看到 status=1（展示中）；管理员可通过参数查看全部
     */
    @GetMapping("/announcement")
    public Result<PageResult<Announcement>> list(@RequestParam(required = false) Integer status,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "5") int size) {
        PageResult<Announcement> pageResult = announcementService.list(status, page, size);
        return Result.success(pageResult);
    }

    /**
     * 公告详情
     */
    @GetMapping("/announcement/{id}")
    public Result<Announcement> detail(@PathVariable Integer id) {
        Announcement announcement = announcementService.detail(id);
        return Result.success(announcement);
    }

    /**
     * 发布公告（管理员）
     */
    @AdminRequired
    @PostMapping("/announcement")
    public Result<Announcement> create(@RequestAttribute("userId") Integer adminId,
                                        @Valid @RequestBody AnnouncementCreateDTO dto) {
        Announcement announcement = announcementService.create(adminId, dto.getTitle(), dto.getContent());
        return Result.success(announcement);
    }

    /**
     * 修改公告（管理员），status 可控制显隐
     */
    @AdminRequired
    @PutMapping("/announcement/{id}")
    public Result<?> update(@PathVariable Integer id,
                           @Valid @RequestBody AnnouncementUpdateDTO dto) {
        announcementService.update(id, dto.getTitle(), dto.getContent(), dto.getStatus());
        return Result.success();
    }

    /**
     * 删除公告（管理员）
     */
    @AdminRequired
    @DeleteMapping("/announcement/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        announcementService.delete(id);
        return Result.success();
    }
}
