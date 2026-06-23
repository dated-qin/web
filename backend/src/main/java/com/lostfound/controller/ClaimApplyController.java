package com.lostfound.controller;

import com.lostfound.annotation.AdminRequired;
import com.lostfound.common.PageResult;
import com.lostfound.common.Result;
import com.lostfound.dto.ClaimAuditDTO;
import com.lostfound.dto.ClaimCreateDTO;
import com.lostfound.entity.ClaimApply;
import com.lostfound.service.ClaimApplyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ClaimApplyController {

    private final ClaimApplyService claimApplyService;

    public ClaimApplyController(ClaimApplyService claimApplyService) {
        this.claimApplyService = claimApplyService;
    }

    /**
     * 发起认领申请
     */
    @PostMapping("/claim")
    public Result<ClaimApply> create(@RequestAttribute("userId") Integer userId,
                                     @Valid @RequestBody ClaimCreateDTO dto) {
        ClaimApply claim = claimApplyService.apply(userId, dto.getItemId(), dto.getApplyDesc());
        return Result.success(claim);
    }

    /**
     * 我的认领申请列表
     */
    @GetMapping("/claim/my")
    public Result<PageResult<ClaimApply>> myList(@RequestAttribute("userId") Integer userId,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        PageResult<ClaimApply> pageResult = claimApplyService.myList(userId, page, size);
        return Result.success(pageResult);
    }

    /**
     * 管理员查看认领列表（手写XML关联查询用户和物品信息）
     */
    @AdminRequired
    @GetMapping("/claim/admin")
    public Result<PageResult<ClaimApply>> adminList(@RequestParam(required = false) Integer status,
                                                     @RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        PageResult<ClaimApply> pageResult = claimApplyService.adminList(status, page, size);
        return Result.success(pageResult);
    }

    /**
     * 审核认领申请（事务：通过时更新物品状态 + 自动驳回冲突申请）
     */
    @AdminRequired
    @PutMapping("/claim/{id}/audit")
    public Result<?> audit(@PathVariable Integer id,
                          @RequestAttribute("userId") Integer adminId,
                          @Valid @RequestBody ClaimAuditDTO dto) {
        claimApplyService.audit(id, dto.getStatus(), dto.getAuditComment(), adminId);
        return Result.success();
    }
}
