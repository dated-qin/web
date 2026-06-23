package com.lostfound.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClaimAuditDTO {

    @NotNull(message = "审核状态不能为空")
    private Integer status;  // 1-通过，2-驳回

    private String auditComment;
}
