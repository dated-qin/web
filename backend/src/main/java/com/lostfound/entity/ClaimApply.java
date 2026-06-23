package com.lostfound.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClaimApply {
    private Integer id;
    private Integer itemId;
    private Integer applicantId;
    private String applyDesc;
    private Integer status;          // 0-待审核，1-通过，2-驳回
    private LocalDateTime auditTime;
    private Integer auditAdminId;
    private String auditComment;
    private LocalDateTime createTime;

    // 关联字段（手写XML关联查询）
    private String itemTitle;        // 物品标题
    private String applicantName;    // 申请人姓名
    private String applicantPhone;   // 申请人手机号
}
