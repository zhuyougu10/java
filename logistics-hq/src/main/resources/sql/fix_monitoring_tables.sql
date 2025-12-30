-- 修复监控表缺失del_flag字段的问题
-- 如果表已经存在，请执行以下ALTER TABLE语句

-- 1. 为hq_project_monitoring表添加del_flag字段
ALTER TABLE `hq_project_monitoring` 
ADD COLUMN `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）' 
AFTER `update_time`;

-- 2. 为hq_monitoring_appeal表添加del_flag字段
ALTER TABLE `hq_monitoring_appeal` 
ADD COLUMN `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）' 
AFTER `update_time`;

-- 3. 为hq_monitoring_appeal表添加remark字段
ALTER TABLE `hq_monitoring_appeal` 
ADD COLUMN `remark` varchar(500) DEFAULT NULL COMMENT '备注' 
AFTER `new_planned_date`;

-- 4. 确保现有数据的del_flag字段值为'0'（代表存在）
UPDATE `hq_project_monitoring` SET `del_flag` = '0' WHERE `del_flag` IS NULL;
UPDATE `hq_monitoring_appeal` SET `del_flag` = '0' WHERE `del_flag` IS NULL;
