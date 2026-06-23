package com.lostfound.service.impl;

import com.lostfound.common.PageResult;
import com.lostfound.entity.ClaimApply;
import com.lostfound.entity.Item;
import com.lostfound.exception.BusinessException;
import com.lostfound.mapper.ClaimApplyMapper;
import com.lostfound.mapper.ItemMapper;
import com.lostfound.service.ClaimApplyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClaimApplyServiceImpl implements ClaimApplyService {

    private final ClaimApplyMapper claimApplyMapper;
    private final ItemMapper itemMapper;

    public ClaimApplyServiceImpl(ClaimApplyMapper claimApplyMapper, ItemMapper itemMapper) {
        this.claimApplyMapper = claimApplyMapper;
        this.itemMapper = itemMapper;
    }

    @Override
    public ClaimApply apply(Integer applicantId, Integer itemId, String applyDesc) {
        // 1. 校验物品存在
        Item item = itemMapper.findById(itemId);
        if (item == null) {
            throw new BusinessException(404, "物品不存在");
        }
        // 2. 校验物品状态为待认领(0)
        if (item.getStatus() != 0) {
            throw new BusinessException("该物品当前不可认领");
        }
        // 3. 校验申请人不是物品发布者（§6.2）
        if (item.getUserId().equals(applicantId)) {
            throw new BusinessException("无法认领自己发布的物品");
        }
        // 4. 防止重复申请（UNIQUE(item_id, applicant_id) 约束 + 业务校验）
        ClaimApply existing = claimApplyMapper.findByItemIdAndApplicantId(itemId, applicantId);
        if (existing != null) {
            throw new BusinessException("您已申请过认领该物品，请勿重复申请");
        }

        ClaimApply claim = new ClaimApply();
        claim.setItemId(itemId);
        claim.setApplicantId(applicantId);
        claim.setApplyDesc(applyDesc);
        claimApplyMapper.insert(claim);
        return claim;
    }

    @Override
    public PageResult<ClaimApply> myList(Integer applicantId, int page, int size) {
        int offset = (page - 1) * size;
        List<ClaimApply> records = claimApplyMapper.findByApplicantId(applicantId, offset, size);
        long total = claimApplyMapper.countByApplicantId(applicantId);
        return new PageResult<>(total, records);
    }

    @Override
    public PageResult<ClaimApply> adminList(Integer status, int page, int size) {
        int offset = (page - 1) * size;
        List<ClaimApply> records = claimApplyMapper.findByStatus(status, offset, size);
        long total = claimApplyMapper.countByStatus(status);
        return new PageResult<>(total, records);
    }

    @Override
    @Transactional
    public void audit(Integer claimId, Integer status, String auditComment, Integer adminId) {
        // 1. 校验申请存在
        ClaimApply claim = claimApplyMapper.findById(claimId);
        if (claim == null) {
            throw new BusinessException(404, "认领申请不存在");
        }
        // 2. 校验申请状态为待审核(0)
        if (claim.getStatus() != 0) {
            throw new BusinessException("该申请已审核，无法重复操作");
        }
        // 3. 校验关联物品状态（仅通过时需要物品仍为待认领）
        if (status == 1) {
            Item item = itemMapper.findById(claim.getItemId());
            if (item == null) {
                throw new BusinessException(404, "关联物品不存在");
            }
            if (item.getStatus() != 0) {
                throw new BusinessException("该物品已被认领或已过期，无法通过审核");
            }
        }

        // 4. 更新申请审核状态
        claimApplyMapper.updateAudit(claimId, status, auditComment, adminId);

        // 5. 审核通过：同步更新物品状态 + 自动驳回同一物品下其他待审核申请（§6.2 / §6.3）
        if (status == 1) {
            itemMapper.updateStatus(claim.getItemId(), 1);
            claimApplyMapper.rejectOthersByItemId(claim.getItemId(), claimId);
        }
    }
}
