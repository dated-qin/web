package com.lostfound.task;

import com.lostfound.mapper.ItemMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 定时任务：物品过期自动下架 + 自动驳回待审核申请（§6.5 + §6.3）
 */
@Component
public class ItemExpireTask {

    private static final Logger log = LoggerFactory.getLogger(ItemExpireTask.class);

    private final ItemMapper itemMapper;

    public ItemExpireTask(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    /**
     * 每天凌晨 2 点执行
     * 事务内：先更新过期物品状态，再批量驳回其待审核申请
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void expireItems() {
        log.info("定时任务开始：过期物品下架");

        // 1. 将发布超过30天且仍为待认领(0)的物品标记为已过期(2)
        int expiredCount = itemMapper.expireItems(30);
        log.info("标记过期物品 {} 条", expiredCount);

        // 2. 将已过期物品下所有待审核(0)的认领申请自动驳回（§6.3）
        int rejectedCount = itemMapper.rejectClaimsByExpiredItems(30);
        log.info("自动驳回待审核申请 {} 条", rejectedCount);

        log.info("定时任务完成：过期 {} 条物品，驳回 {} 条申请", expiredCount, rejectedCount);
    }
}
