-- ===================================================================
-- ZhiYuan-Library 基础数据库初始化脚本（MySQL 8.x, utf8mb4）
-- 说明：仅包含脚手架最小基础用户表结构，业务表请按实际需求自行扩展。
-- ===================================================================

CREATE DATABASE IF NOT EXISTS `zhiyuan_library`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `zhiyuan_library`;

CREATE TABLE IF NOT EXISTS `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键 ID',
  `username`    VARCHAR(50)  NOT NULL                COMMENT '登录用户名（唯一）',
  `password`    VARCHAR(100) NOT NULL                COMMENT 'BCrypt 加密密码',
  `name`        VARCHAR(50)  NULL     DEFAULT NULL   COMMENT '显示名称 / 昵称',
  `role_type`   VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色类型（ADMIN / USER）',
  `email`       VARCHAR(100) NULL     DEFAULT NULL   COMMENT '联系邮箱',
  `avatar`      VARCHAR(255) NULL     DEFAULT NULL   COMMENT '头像路径',
  `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '账号状态（0 禁用 / 1 正常）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '基础用户表（脚手架模板）';

-- 内置默认管理员账号（用户名：admin，初始密码：admin123，生产环境请务必修改密码）
INSERT IGNORE INTO `user` (`username`, `password`, `name`, `role_type`, `status`)
VALUES ('admin', '$2a$10$b3NM3DdaAhRtxpJrsp0xM.RNxj2qIjXLkR725RNOu6EKIRQ1Qkg06', '系统管理员', 'ADMIN', 1);
