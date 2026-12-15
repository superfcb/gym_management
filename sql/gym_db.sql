-- ============================================================
-- 健身房信息管理系统 数据库初始化脚本
-- 数据库：MySQL 8.0+
-- 说明：在 MySQL 命令行或 Navicat 中执行本脚本，会重建 gym_db 库
--       并写入管理员、会员、课程、器材的初始数据。
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS `gym_db`;
CREATE DATABASE `gym_db`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE `gym_db`;

-- ------------------------------------------------------------
-- 1. 管理员表 admin
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '管理员编号',
  `username` VARCHAR(255) NOT NULL COMMENT '登录账号',
  `password` VARCHAR(255) NOT NULL COMMENT '登录密码',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_admin_username` (`username`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员表';

INSERT INTO `admin` (`id`, `username`, `password`) VALUES
  (1, 'admin1', '123456');

-- ------------------------------------------------------------
-- 2. 会员表 member
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `id`       BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会员编号',
  `username` VARCHAR(255) NOT NULL COMMENT '会员登录名',
  `password` VARCHAR(255) NOT NULL COMMENT '会员登录密码',
  `name`     VARCHAR(255) DEFAULT NULL COMMENT '会员姓名',
  `phone`    VARCHAR(255) DEFAULT NULL COMMENT '联系电话',
  `email`    VARCHAR(255) DEFAULT NULL COMMENT '电子邮箱',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_username` (`username`),
  KEY `idx_member_name` (`name`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '会员表';

INSERT INTO `member` (`id`, `username`, `password`, `name`, `phone`, `email`) VALUES
  (2,  'chen', '123456', '陈某', '13937192220', 'chen@qq.com'),
  (7,  'fan',  '123456', NULL,   '13615245870', 'leetcodetan@qq.com'),
  (8,  'gao',  '123456', NULL,   '13648535585', 'gao@qq.com'),
  (9,  'guan', '123456', NULL,   '13548564587', 'guan@qq.com'),
  (10, 'dong', '123456', NULL,   '15756452548', 'dong@qq.com'),
  (11, 'guo',  '123456', NULL,   '13845256854', 'guo@qq.com');

-- ------------------------------------------------------------
-- 3. 课程表 course
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程编号',
  `name`        VARCHAR(255) NOT NULL COMMENT '课程名称',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '课程简介',
  `schedule`    VARCHAR(255) DEFAULT NULL COMMENT '上课时间',
  `capacity`    INT          DEFAULT NULL COMMENT '最大容纳人数',
  PRIMARY KEY (`id`),
  KEY `idx_course_name` (`name`),
  CONSTRAINT `chk_course_capacity` CHECK (`capacity` IS NULL OR `capacity` >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程表';

INSERT INTO `course` (`id`, `name`, `description`, `schedule`, `capacity`) VALUES
  (1,  '瑜伽基础班',        '瑜伽入门课程，提升柔韧性',            '周一 18:00-19:00', 20),
  (2,  'HIIT 高强度间歇训练', '燃烧脂肪、增强耐力的快速课程。',      '周三 19:00-20:00', 15),
  (3,  '杠铃力量训练',      '通过杠铃训练增强核心力量与肌肉。',    '周五 18:30-20:00', 25),
  (4,  '普拉提训练',        '强化核心肌群，改善体态。',            '周二 19:00-20:00', 18),
  (9,  '搏击操课程',        '减压燃脂、提升身体协调性',            '周五 17:00-18:00', 30),
  (10, 'TRX 悬挂训练课',    '自重抗阻、全身锻炼',                  '周日 20:00-21:00', 27),
  (11, '有氧舞蹈班',        '节奏欢快、趣味燃脂',                  '周四 18:00-19:00', 50),
  (12, '核心训练课',        '腹肌强化、稳定性提升',                '周六 13:00-15:00', 20);

-- ------------------------------------------------------------
-- 4. 器材表 equipment
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `equipment`;
CREATE TABLE `equipment` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '器材编号',
  `name`          VARCHAR(255) NOT NULL COMMENT '器材名称',
  `type`          VARCHAR(255) DEFAULT NULL COMMENT '器材类别',
  `purchase_date` VARCHAR(255) DEFAULT NULL COMMENT '购买日期',
  `status`        VARCHAR(255) DEFAULT NULL COMMENT '使用状态（可用/维修中/报废）',
  PRIMARY KEY (`id`),
  KEY `idx_equipment_status` (`status`),
  CONSTRAINT `chk_equipment_status`
    CHECK (`status` IS NULL OR `status` IN ('可用', '维修中', '报废'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '器材表';

INSERT INTO `equipment` (`id`, `name`, `type`, `purchase_date`, `status`) VALUES
  (7,  '跑步机 A',   '有氧器械',     '2024-11-15', '维修中'),
  (8,  '跑步机 B',   '有氧器械',     '2025-03-01', '可用'),
  (11, '哑铃 A',     '力量器械',     '2025-01-11', '可用'),
  (12, '哑铃 B',     '力量器械',     '2025-05-10', '报废'),
  (13, '脚举机 A',   '力量训练器械', '2025-07-11', '可用'),
  (14, '脚举机 B',   '力量训练器械', '2025-08-10', '维修中'),
  (15, '动感单车 A', '有氧器械',     '2024-12-20', '可用'),
  (16, '动感单车 B', '有氧器械',     '2025-01-25', '可用');

-- ------------------------------------------------------------
-- 5. 预约（报名）表 enrollments
--    外键：course_id -> course(id)，member_id -> member(id)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `enrollments`;
CREATE TABLE `enrollments` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报名记录编号',
  `course_id`   BIGINT       NOT NULL COMMENT '课程编号',
  `member_id`   BIGINT       NOT NULL COMMENT '会员编号',
  `enroll_date` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `status`      VARCHAR(255) DEFAULT '已报名' COMMENT '报名状态（已报名/已取消）',
  PRIMARY KEY (`id`),
  KEY `idx_enroll_course` (`course_id`),
  KEY `idx_enroll_member_course` (`member_id`, `course_id`),
  CONSTRAINT `fk_enroll_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_enroll_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`id`)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_enrollment_status`
    CHECK (`status` IS NULL OR `status` IN ('已报名', '已取消'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '课程预约表';

-- 预约初始数据留空，便于按报告中的测试用例验证“预约成功/重复预约/已满”等场景

-- ------------------------------------------------------------
-- 6. 视图：会员报名信息
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW `member_enroll_view` AS
SELECT e.`id`          AS `enrollment_id`,
       m.`id`          AS `member_id`,
       COALESCE(NULLIF(m.`name`, ''), m.`username`) AS `member_name`,
       m.`username`    AS `username`,
       c.`id`          AS `course_id`,
       c.`name`        AS `course_name`,
       e.`enroll_date` AS `enroll_date`,
       e.`status`      AS `status`
FROM `member` m
JOIN `enrollments` e ON m.`id` = e.`member_id`
JOIN `course` c      ON c.`id` = e.`course_id`;

-- ------------------------------------------------------------
-- 7. 触发器：预约时校验课程容量与重复预约
--    （业务层也会校验，数据库触发器作为最后一道防线）
-- ------------------------------------------------------------
DELIMITER $$
DROP TRIGGER IF EXISTS `trg_enrollment_check`$$
CREATE TRIGGER `trg_enrollment_check`
BEFORE INSERT ON `enrollments`
FOR EACH ROW
BEGIN
  DECLARE v_capacity     INT DEFAULT NULL;
  DECLARE v_count        INT DEFAULT 0;
  DECLARE v_course_count INT DEFAULT 0;

  IF NEW.`status` = '已报名' THEN
    SELECT COUNT(*) INTO v_course_count
    FROM `course` WHERE `id` = NEW.`course_id`;
    IF v_course_count = 0 THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '课程不存在';
    END IF;

    IF EXISTS (SELECT 1 FROM `enrollments`
               WHERE `member_id` = NEW.`member_id`
                 AND `course_id` = NEW.`course_id`
                 AND `status` = '已报名') THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '请勿重复报名同一课程';
    END IF;

    SELECT `capacity` INTO v_capacity
    FROM `course` WHERE `id` = NEW.`course_id`;
    IF v_capacity IS NULL THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '课程未设置报名人数上限';
    END IF;

    SELECT COUNT(*) INTO v_count
    FROM `enrollments`
    WHERE `course_id` = NEW.`course_id` AND `status` = '已报名';
    IF v_count >= v_capacity THEN
      SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '课程报名人数已满';
    END IF;
  END IF;
END$$

DROP TRIGGER IF EXISTS `trg_course_capacity_update`$$
CREATE TRIGGER `trg_course_capacity_update`
BEFORE UPDATE ON `course`
FOR EACH ROW
BEGIN
  DECLARE v_active INT DEFAULT 0;

  IF NEW.`capacity` IS NOT NULL THEN
    SELECT COUNT(*) INTO v_active
    FROM `enrollments`
    WHERE `course_id` = NEW.`id` AND `status` = '已报名';
    IF NEW.`capacity` < v_active THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = '容量不能小于当前已报名人数';
    END IF;
  END IF;
END$$
DELIMITER ;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 8. 常用查询示例（可选执行）
-- ------------------------------------------------------------
-- 查看全部课程及已报名人数
-- SELECT c.*, (SELECT COUNT(*) FROM enrollments e
--              WHERE e.course_id = c.id AND e.status = '已报名') AS enrolled
-- FROM course c ORDER BY c.id;

-- 查看会员报名明细（视图）
-- SELECT * FROM member_enroll_view ORDER BY enroll_date DESC;
