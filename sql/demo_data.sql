-- ============================================================
-- 可选演示数据（在 sql/gym_db.sql 初始化后执行）
-- 用于让概览页、我的课程、预约管理页面有内容可展示。
-- 不会删除已有数据；重复执行不会重复插入。
-- ============================================================
USE `gym_db`;

INSERT INTO `enrollments` (`course_id`, `member_id`, `status`)
SELECT 11, 7, '已报名'
WHERE NOT EXISTS (SELECT 1 FROM `enrollments`
                  WHERE `member_id` = 7 AND `course_id` = 11 AND `status` = '已报名');

INSERT INTO `enrollments` (`course_id`, `member_id`, `status`)
SELECT 1, 2, '已报名'
WHERE NOT EXISTS (SELECT 1 FROM `enrollments`
                  WHERE `member_id` = 2 AND `course_id` = 1 AND `status` = '已报名');

INSERT INTO `enrollments` (`course_id`, `member_id`, `status`)
SELECT 2, 8, '已报名'
WHERE NOT EXISTS (SELECT 1 FROM `enrollments`
                  WHERE `member_id` = 8 AND `course_id` = 2 AND `status` = '已报名');

INSERT INTO `enrollments` (`course_id`, `member_id`, `status`)
SELECT 9, 9, '已报名'
WHERE NOT EXISTS (SELECT 1 FROM `enrollments`
                  WHERE `member_id` = 9 AND `course_id` = 9 AND `status` = '已报名');

INSERT INTO `enrollments` (`course_id`, `member_id`, `status`)
SELECT 12, 10, '已报名'
WHERE NOT EXISTS (SELECT 1 FROM `enrollments`
                  WHERE `member_id` = 10 AND `course_id` = 12 AND `status` = '已报名');
