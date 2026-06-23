-- ============================================
-- 校园失物招领管理系统 - 数据库初始化脚本
-- ============================================

-- 创建数据库（手动执行，或由 DBA 预先创建）
-- CREATE DATABASE lost_found DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE lost_found;

-- ----------------------------
-- 表1：user（用户表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`          INT           NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)   NOT NULL COMMENT '学号/工号',
    `password`    VARCHAR(255)  NOT NULL COMMENT 'BCrypt加密密码',
    `real_name`   VARCHAR(20)   NOT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(11)   DEFAULT NULL COMMENT '联系电话',
    `role`        TINYINT       NOT NULL DEFAULT 0 COMMENT '0-普通用户，1-管理员',
    `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '0-正常，1-禁用',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- 表2：item（物品表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `item` (
    `id`          INT           NOT NULL AUTO_INCREMENT COMMENT '物品ID',
    `user_id`     INT           NOT NULL COMMENT '发布者ID',
    `type`        TINYINT       NOT NULL COMMENT '0-失物，1-拾物',
    `title`       VARCHAR(100)  NOT NULL COMMENT '物品名称',
    `category`    VARCHAR(20)   NOT NULL COMMENT '分类',
    `lost_place`  VARCHAR(100)  DEFAULT NULL COMMENT '丢失/捡拾地点',
    `description` TEXT          DEFAULT NULL COMMENT '详细描述',
    `image_url`   VARCHAR(255)  DEFAULT NULL COMMENT '图片路径',
    `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '0-待认领，1-已认领，2-已过期',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `expire_time` DATETIME      DEFAULT NULL COMMENT '过期时间（create_time+30天）',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_type_status` (`type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品表';

-- ----------------------------
-- 表3：claim_apply（认领申请表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `claim_apply` (
    `id`             INT           NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `item_id`        INT           NOT NULL COMMENT '认领的物品ID',
    `applicant_id`   INT           NOT NULL COMMENT '申请人ID',
    `apply_desc`     VARCHAR(500)  NOT NULL COMMENT '证明描述',
    `status`         TINYINT       NOT NULL DEFAULT 0 COMMENT '0-待审核，1-通过，2-驳回',
    `audit_time`     DATETIME      DEFAULT NULL COMMENT '审核时间',
    `audit_admin_id` INT           DEFAULT NULL COMMENT '审核管理员ID',
    `audit_comment`  VARCHAR(255)  DEFAULT NULL COMMENT '审核意见',
    `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_item_applicant` (`item_id`, `applicant_id`),
    INDEX `idx_item_id` (`item_id`),
    INDEX `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='认领申请表';

-- ----------------------------
-- 表4：announcement（公告表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `announcement` (
    `id`              INT           NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`           VARCHAR(100)  NOT NULL COMMENT '公告标题',
    `content`         TEXT          DEFAULT NULL COMMENT '公告内容',
    `create_admin_id` INT           NOT NULL COMMENT '发布人ID',
    `create_time`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '0-隐藏，1-展示',
    `update_time`     DATETIME      DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后修改时间',
    PRIMARY KEY (`id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- ----------------------------
-- 表5：category_dict（类别字典表）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `category_dict` (
    `id`            INT          NOT NULL AUTO_INCREMENT,
    `category_name` VARCHAR(20)  NOT NULL COMMENT '类别名称',
    `sort_order`    INT          DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='类别字典表';

-- ----------------------------
-- 初始数据
-- ----------------------------

-- 管理员账号（密码：admin123，BCrypt加密）
-- BCrypt hash for "admin123": $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi
INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1, 0);

-- 初始类别数据
INSERT INTO `category_dict` (`category_name`, `sort_order`) VALUES
('证件类', 1),
('电子类', 2),
('生活用品', 3),
('服饰类', 4),
('其他', 5);
