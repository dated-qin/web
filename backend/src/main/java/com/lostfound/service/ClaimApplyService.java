package com.lostfound.service;

import com.lostfound.common.PageResult;
import com.lostfound.entity.ClaimApply;

public interface ClaimApplyService {

    /**
     * 发起认领申请
     */
    ClaimApply apply(Integer applicantId, Integer itemId, String applyDesc);

    /**
     * 我的认领列表（分页）
     */
    PageResult<ClaimApply> myList(Integer applicantId, int page, int size);

    /**
     * 管理员查看认领列表（按状态筛选 + 分页）
     */
    PageResult<ClaimApply> adminList(Integer status, int page, int size);

    /**
     * 审核认领申请（事务：通过时更新物品状态 + 自动驳回冲突申请）
     */
    void audit(Integer claimId, Integer status, String auditComment, Integer adminId);
}
