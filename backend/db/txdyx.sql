-- ============================================================
-- 同学带一下-校园代取快递系统 - 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_general_ci
-- 版本: v0.1.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS `txdyx`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE `txdyx`;

-- ============================================================
-- 1. 用户表 (user)
-- ============================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`              BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `student_no`      VARCHAR(32)           DEFAULT NULL                  COMMENT '学号',
    `password`        VARCHAR(255) NOT NULL                               COMMENT '密码，BCrypt加密',
    `nickname`        VARCHAR(64)  NOT NULL                               COMMENT '昵称',
    `email`           VARCHAR(128) NOT NULL                               COMMENT '邮箱（找回密码用）',
    `avatar`          VARCHAR(512)          DEFAULT NULL                 COMMENT '头像URL（MinIO路径）',
    `avatar_status`   TINYINT      NOT NULL DEFAULT 0                     COMMENT '头像状态：0正常 1违规封禁（头像已重置为默认）',
    `avatar_ban_reason` VARCHAR(255)          DEFAULT NULL                 COMMENT '头像封禁原因（反馈给用户，提示重新上传）',
    `gender`          TINYINT      NOT NULL DEFAULT 0                     COMMENT '性别：0未知 1男 2女',
    `dorm_room_id`    BIGINT                DEFAULT NULL                 COMMENT '绑定宿舍ID，关联dorm_room.id',
    `order_count`     INT          NOT NULL DEFAULT 0                     COMMENT '累计下单数',
    `role_id` BIGINT DEFAULT NULL COMMENT '角色ID，关联sys_role.id，NULL为学生',
    `status`          TINYINT      NOT NULL DEFAULT 0                     COMMENT '状态：0正常 1禁用',
    `last_login_time` DATETIME              DEFAULT NULL                 COMMENT '最后登录时间',
    `created_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_no` (`student_no`),
    UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ============================================================
-- 2. 骑手表 (rider)
-- ============================================================
DROP TABLE IF EXISTS `rider`;
CREATE TABLE `rider` (
    `id`               BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `user_id`          BIGINT       NOT NULL                               COMMENT '关联用户ID，关联user.id',
    `real_name`        VARCHAR(64)  NOT NULL                               COMMENT '真实姓名（审核材料）',
    `id_card_photo`    VARCHAR(512) NOT NULL                               COMMENT '学生证正面照URL（MinIO路径）',
    `credit_score`     INT          NOT NULL DEFAULT 100                  COMMENT '信用分，默认100',
    `accept_count`     INT          NOT NULL DEFAULT 0                     COMMENT '累计接单数',
    `audit_status`     TINYINT      NOT NULL DEFAULT 0                     COMMENT '审核状态：0待审核 1通过 2驳回',
    `audit_user_id`    BIGINT                DEFAULT NULL                 COMMENT '审核人ID（管理员），关联user.id',
    `application_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP     COMMENT '提交申请时间',
    `audit_time`   DATETIME              DEFAULT NULL                 COMMENT '审核时间',
    `audit_remark`     VARCHAR(256)          DEFAULT NULL                 COMMENT '审核备注/驳回原因',
    `status`           TINYINT      NOT NULL DEFAULT 0                     COMMENT '骑手状态：0正常 1禁用',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='骑手表';

-- ============================================================
-- 3. 钱包表 (wallet)
-- ============================================================
DROP TABLE IF EXISTS `wallet`;
CREATE TABLE `wallet` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `user_id`     BIGINT        NOT NULL                               COMMENT '用户ID，关联user.id',
    `balance`     DECIMAL(10,2) NOT NULL DEFAULT 0.00                  COMMENT '可用余额',
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)    NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='钱包表';

-- ============================================================
-- 4. 钱包流水表 (wallet_transaction)
-- ============================================================
DROP TABLE IF EXISTS `wallet_transaction`;
CREATE TABLE `wallet_transaction` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `user_id`        BIGINT        NOT NULL                               COMMENT '用户ID（谁的余额变动）',
    `order_no`       VARCHAR(64)            DEFAULT NULL                 COMMENT '关联订单号，充值/提现时为NULL',
    `type`           VARCHAR(32)  NOT NULL                               COMMENT '类型：RECHARGE充值 PAY支付赏金 REFUND退款 RELEASE释放赏金 WITHDRAW提现',
    `amount`         DECIMAL(10,2) NOT NULL                               COMMENT '变动金额，正数入账负数出账',
    `balance_before` DECIMAL(10,2) NOT NULL                               COMMENT '变动前余额',
    `balance_after`  DECIMAL(10,2) NOT NULL                               COMMENT '变动后余额',
    `pay_channel`    VARCHAR(32)            DEFAULT NULL                 COMMENT '支付渠道：MOCK模拟 WECHAT微信 ALIPAY支付宝',
    `trade_no`       VARCHAR(128)           DEFAULT NULL                 COMMENT '第三方交易号（接真实支付后有值）',
    `status`         VARCHAR(32)  NOT NULL DEFAULT 'SUCCESS'              COMMENT '状态：SUCCESS成功 FAIL失败 PENDING待处理',
    `remark`         VARCHAR(256)           DEFAULT NULL                 COMMENT '备注',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`     TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_type_status` (`type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='钱包流水表';

-- ============================================================
-- 5. 驿站点表 (station)
-- ============================================================
DROP TABLE IF EXISTS `station`;
CREATE TABLE `station` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `name`        VARCHAR(64)  NOT NULL                               COMMENT '驿站名称，如"北区菜鸟驿站"',
    `type`        TINYINT      NOT NULL DEFAULT 1                     COMMENT '类型：1校内 2校外',
    `address`     VARCHAR(256)          DEFAULT NULL                 COMMENT '详细地址',
    `sort_order`  INT          NOT NULL DEFAULT 0                     COMMENT '排序权重，默认0',
    `status`      TINYINT      NOT NULL DEFAULT 0                     COMMENT '状态：0正常 1停用',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='驿站点表';

-- ============================================================
-- 6. 宿舍区表 (dorm_area)
-- ============================================================
DROP TABLE IF EXISTS `dorm_area`;
CREATE TABLE `dorm_area` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `name`        VARCHAR(64) NOT NULL                               COMMENT '区名，如"北区""南区"',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)  NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='宿舍区表';

-- ============================================================
-- 7. 楼栋表 (dorm_building)
-- ============================================================
DROP TABLE IF EXISTS `dorm_building`;
CREATE TABLE `dorm_building` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `area_id`     BIGINT      NOT NULL                               COMMENT '所属区ID，关联dorm_area.id',
    `name`        VARCHAR(64) NOT NULL                               COMMENT '楼栋号，如"3号楼"',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)  NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_area_id` (`area_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='楼栋表';

-- ============================================================
-- 8. 楼层表 (dorm_floor)
-- ============================================================
DROP TABLE IF EXISTS `dorm_floor`;
CREATE TABLE `dorm_floor` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `building_id` BIGINT      NOT NULL                               COMMENT '所属楼栋ID，关联dorm_building.id',
    `floor_num`   INT         NOT NULL                               COMMENT '楼层号，如3',
    `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)  NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_building_id` (`building_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='楼层表';

-- ============================================================
-- 9. 宿舍表 (dorm_room)
-- ============================================================
DROP TABLE IF EXISTS `dorm_room`;
CREATE TABLE `dorm_room` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `floor_id`    BIGINT       NOT NULL                               COMMENT '所属楼层ID，关联dorm_floor.id',
    `room_num`    VARCHAR(32)  NOT NULL                               COMMENT '宿舍号，如"301"',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_floor_id` (`floor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='宿舍表';

-- ============================================================
-- 10. 订单表 (orders)
-- ============================================================
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `order_no`         VARCHAR(64)  NOT NULL                               COMMENT '订单编号，雪花算法生成',
    `user_id`          BIGINT        NOT NULL                               COMMENT '发单人ID，关联user.id',
    `rider_id`         BIGINT                 DEFAULT NULL                 COMMENT '代取人ID，关联user.id（接单前为NULL）',
    `station_id`       BIGINT        NOT NULL                               COMMENT '取件驿站ID，关联station.id',
    `pickup_code`      VARCHAR(64)            DEFAULT NULL                 COMMENT '快递取件码',
    `express_desc`     VARCHAR(512)           DEFAULT NULL                 COMMENT '快递描述（大小/类型/备注）',
    `dorm_room_id`     BIGINT                 DEFAULT NULL                 COMMENT '送达宿舍ID，关联dorm_room.id',
    `delivery_address` VARCHAR(256)           DEFAULT NULL                 COMMENT '送达地址快照，如"北区3号楼301"',
    `bounty`           DECIMAL(10,2) NOT NULL                               COMMENT '赏金金额',
    `expect_time`      DATETIME               DEFAULT NULL                 COMMENT '期望送达时间',
    `status`           TINYINT      NOT NULL DEFAULT 0                     COMMENT '订单状态：0待支付 1待接单 2已接单 3配送中 4已送达 5已完成 6已取消',
    `pay_time`         DATETIME               DEFAULT NULL                 COMMENT '支付时间（10分钟取消窗口计算起点）',
    `accept_time`      DATETIME               DEFAULT NULL                 COMMENT '接单时间',
    `pickup_time`      DATETIME               DEFAULT NULL                 COMMENT '取件时间（上传取件照片时写入）',
    `deliver_time`     DATETIME               DEFAULT NULL                 COMMENT '送达时间（上传送达照片时写入）',
    `complete_time`    DATETIME               DEFAULT NULL                 COMMENT '完成时间（发单人确认后写入）',
    `cancel_time`      DATETIME               DEFAULT NULL                 COMMENT '取消时间',
    `cancel_reason`    VARCHAR(256)           DEFAULT NULL                 COMMENT '取消原因',
    `is_auto_dispatch` TINYINT      NOT NULL DEFAULT 0                     COMMENT '是否系统自动派单：0否 1是',
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`       TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_rider_id` (`rider_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- ============================================================
-- 11. 订单照片表 (order_photo)
-- ============================================================
DROP TABLE IF EXISTS `order_photo`;
CREATE TABLE `order_photo` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT                COMMENT '主键ID，自增',
    `order_id`    BIGINT       NOT NULL                               COMMENT '订单ID，关联orders.id',
    `url`         VARCHAR(512) NOT NULL                               COMMENT '照片URL（MinIO路径）',
    `type`        TINYINT      NOT NULL                               COMMENT '照片类型：1取件照片 2送达照片',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP                               COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0                     COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_order_id_type` (`order_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单照片表';


-- ============================================================
-- 12. 系统角色表 (sys_role)
-- ============================================================
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色编码，如 admin / operator',
  `role_name` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称，如 超级管理员',
  `description` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '角色描述',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0正常 1禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统角色表';


-- ============================================================
-- 13. 系统菜单/权限表 (sys_menu)
-- ============================================================
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父菜单ID，0为顶级',
  `menu_name` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
  `menu_path` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '前端路由路径',
  `perms_code` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '权限标识，如 admin:user:list',
  `menu_type` tinyint NOT NULL COMMENT '类型：1菜单 2按钮',
  `icon` varchar(128) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '菜单图标',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序',
  `visibility` tinyint NOT NULL DEFAULT '0' COMMENT '是否可见：0隐藏 1显示',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0正常 1禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统菜单/权限表';


-- ============================================================
-- 14. 角色-菜单关联表 (sys_role_menu)
-- ============================================================
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`,`menu_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='角色-菜单关联表';


-- ============================================================
-- 15. 协议内容版本表 (sys_agreement)
-- ============================================================
DROP TABLE IF EXISTS `sys_agreement`;
CREATE TABLE `sys_agreement` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `code` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '协议编码：USER_AGREEMENT用户协议 PRIVACY_POLICY隐私政策 RIDER_AGREEMENT骑手协议',
  `version` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '版本号，如 v1.0',
  `title` varchar(128) COLLATE utf8mb4_general_ci NOT NULL COMMENT '协议标题',
  `content` text COLLATE utf8mb4_general_ci NOT NULL COMMENT '协议正文（Markdown）',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0草稿 1发布 2下线',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code_version` (`code`,`version`),
  KEY `idx_code_status` (`code`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='协议内容版本表';


-- ============================================================
-- 16. 协议签署记录表 (user_agreement_record)
-- ============================================================
DROP TABLE IF EXISTS `user_agreement_record`;
CREATE TABLE `user_agreement_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '签署用户ID',
  `agreement_code` varchar(64) COLLATE utf8mb4_general_ci NOT NULL COMMENT '协议编码',
  `agreement_version` varchar(16) COLLATE utf8mb4_general_ci NOT NULL COMMENT '签署的协议版本号',
  `client_ip` varchar(64) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '签署时客户端IP（留痕举证）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签署时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_code_version` (`user_id`,`agreement_code`,`agreement_version`),
  KEY `idx_code_version` (`agreement_code`,`agreement_version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='协议签署记录表';


-- ============================================================
-- 17. 平台公告表 (sys_notice)
-- ============================================================
DROP TABLE IF EXISTS `sys_notice`;
CREATE TABLE `sys_notice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(128) COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告标题',
  `type` tinyint NOT NULL DEFAULT '0' COMMENT '类型：1系统公告 2版本更新 3活动 0其他',
  `content` text COLLATE utf8mb4_general_ci NOT NULL COMMENT '公告正文（Markdown）',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态：0草稿 1已发布 2已下线',
  `top` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否置顶：0否 1是',
  `publish_time` datetime DEFAULT NULL COMMENT '发布时间（首次发布时写入）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_status_top_time` (`status`,`top`,`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='平台公告表';


-- ============================================================
-- 18. AI 模型配置表 (sys_ai_config)
-- ============================================================
DROP TABLE IF EXISTS `sys_ai_config`;
CREATE TABLE `sys_ai_config` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `model_name`   VARCHAR(64)  NOT NULL                COMMENT '模型标识，如 qwen-turbo',
    `display_name` VARCHAR(64)  NOT NULL                COMMENT '展示名称',
    `api_key`      VARCHAR(256) NOT NULL DEFAULT ''     COMMENT '百炼 API Key',
    `base_url`     VARCHAR(256) NOT NULL DEFAULT 'https://dashscope.aliyuncs.com/compatible-mode/v1' COMMENT 'OpenAI 兼容端点',
    `status`       TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0启用 1停用',
    `is_default`   TINYINT      NOT NULL DEFAULT 0      COMMENT '是否默认模型：0否 1是',
    `remark`       VARCHAR(256)          DEFAULT NULL   COMMENT '备注',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`   TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_model_name` (`model_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI 模型配置表';


-- ============================================================
-- 19. AI 对话记录表 (ai_chat_message)
-- ============================================================
DROP TABLE IF EXISTS `ai_chat_message`;
CREATE TABLE `ai_chat_message` (
    `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`    BIGINT      NOT NULL                COMMENT '用户ID，关联user.id',
    `scene`      VARCHAR(32) NOT NULL DEFAULT 'SERVICE_CHAT' COMMENT '场景：SERVICE_CHAT智能客服',
    `role`       VARCHAR(16) NOT NULL                COMMENT '角色：user用户 assistant助手',
    `content`    TEXT        NOT NULL                COMMENT '消息内容',
    `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted` TINYINT(1)  NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_scene` (`user_id`, `scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI 对话记录表';


-- ============================================================
-- 20. 风控告警表 (sys_risk_alert)
-- ============================================================
DROP TABLE IF EXISTS `sys_risk_alert`;
CREATE TABLE `sys_risk_alert` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `risk_type`       VARCHAR(32)   NOT NULL COMMENT '类型：BATCH_REGISTER批量注册 HIGH_CANCEL高频取消 FAKE_ORDER互接刷单 WALLET_LOOP资金闭环',
    `user_id`         BIGINT        NOT NULL COMMENT '主体用户ID',
    `related_user_id` BIGINT                 DEFAULT NULL COMMENT '关联用户ID（刷单场景的另一方）',
    `detail`          VARCHAR(1024) NOT NULL COMMENT '风险描述',
    `metrics`         VARCHAR(1024)          DEFAULT NULL COMMENT '指标快照JSON',
    `status`          TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1已忽略 2已处置',
    `handle_remark`   VARCHAR(256)           DEFAULT NULL COMMENT '处理备注',
    `handled_by`      BIGINT                 DEFAULT NULL COMMENT '处理人（管理员）',
    `handled_at`      DATETIME               DEFAULT NULL COMMENT '处理时间',
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`      TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_type_status` (`risk_type`, `status`),
    KEY `idx_user` (`user_id`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='风控告警表';


-- ============================================================
-- 21. 人工客服工单表 (ai_manual_ticket)
-- ============================================================
DROP TABLE IF EXISTS `ai_manual_ticket`;
CREATE TABLE `ai_manual_ticket` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT       NOT NULL                COMMENT '用户ID，关联user.id',
    `status`      TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0待介入 1处理中 2已关闭',
    `last_remark` VARCHAR(512)          DEFAULT NULL   COMMENT '转人工时的最近一条用户诉求（列表直接可见）',
    `handled_by`  BIGINT                DEFAULT NULL   COMMENT '最近处理人（管理员）',
    `handled_at`  DATETIME              DEFAULT NULL   COMMENT '最近处理时间',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)   NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='人工客服工单表';


-- ============================================================
-- 22. 系统操作日志表 (sys_oper_log)
-- ============================================================
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `oper_user_id`   BIGINT        NOT NULL                COMMENT '操作人用户ID，关联user.id',
    `oper_username`  VARCHAR(64)            DEFAULT NULL   COMMENT '操作人账号快照（学号）',
    `module`         VARCHAR(50)   NOT NULL                COMMENT '操作模块，如 角色管理',
    `type`           TINYINT       NOT NULL                COMMENT '操作类型：0其他 1新增 2修改 3删除 4审核 5状态流转 6权限分配 7导出',
    `description`    VARCHAR(500)           DEFAULT NULL   COMMENT '操作描述',
    `request_method` VARCHAR(10)   NOT NULL                COMMENT '请求方式：GET/POST/PUT/DELETE',
    `request_url`    VARCHAR(255)  NOT NULL                COMMENT '请求URL',
    `request_params` TEXT                   DEFAULT NULL   COMMENT '请求参数（脱敏后JSON，password类字段打码）',
    `status`         TINYINT       NOT NULL                COMMENT '执行结果：1成功 0失败',
    `error_msg`      VARCHAR(1000)          DEFAULT NULL   COMMENT '异常信息（失败时记录）',
    `cost_time`      INT           NOT NULL DEFAULT 0      COMMENT '接口耗时，毫秒',
    `ip`             VARCHAR(64)            DEFAULT NULL   COMMENT '操作IP',
    `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    `updated_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`     TINYINT(1)    NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除（超180天留底清理，网络安全法日志留存不少于六个月）',
    PRIMARY KEY (`id`),
    KEY `idx_oper_user` (`oper_user_id`),
    KEY `idx_module_type` (`module`, `type`),
    KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统操作日志表（仅B端写操作）';

-- ============================================================
-- 23. 系统配置表 (sys_config)
-- ============================================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
    `config_key`    VARCHAR(64)   NOT NULL                COMMENT '配置键，如 captcha.type / mail.host',
    `config_value`  VARCHAR(512)           DEFAULT NULL   COMMENT '配置值',
    `remark`        VARCHAR(128)           DEFAULT NULL   COMMENT '配置说明',
    `is_deleted`    TINYINT(1)    NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除',
    `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统配置表（B端系统配置界面读写：邮件/验证码）';

-- ============================================================
-- 24. 用户头像审核表 (user_avatar_audit)
-- ============================================================
DROP TABLE IF EXISTS `user_avatar_audit`;
CREATE TABLE `user_avatar_audit` (
    `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID，自增',
    `user_id`      BIGINT        NOT NULL                COMMENT '用户ID，关联user.id',
    `avatar`       VARCHAR(512)          DEFAULT NULL   COMMENT '封禁时留存的原头像对象名（恢复头像用）',
    `reason`       VARCHAR(255)          DEFAULT NULL   COMMENT '封禁原因（违规说明）',
    `status`       TINYINT      NOT NULL DEFAULT 1       COMMENT '记录状态：1封禁中 0已恢复',
    `banned_by`    BIGINT                 DEFAULT NULL  COMMENT '封禁操作人（管理员）ID',
    `banned_at`    DATETIME               DEFAULT NULL   COMMENT '封禁时间',
    `restored_by`  BIGINT                 DEFAULT NULL  COMMENT '恢复操作人（管理员）ID',
    `restored_at`  DATETIME               DEFAULT NULL   COMMENT '恢复时间',
    `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`   TINYINT(1)    NOT NULL DEFAULT 0      COMMENT '逻辑删除：0未删除 1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户头像审核表（违规封禁/恢复记录）';
