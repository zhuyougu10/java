-- 修复 hq_countersign 表的 operator_org 字段问题
-- 方案一：为字段添加默认值
ALTER TABLE `hq_countersign` 
MODIFY COLUMN `operator_org` BIGINT(20) DEFAULT 0 COMMENT '经办方（0:学校方、1:施工方、2:监理方）';

-- 方案二：如果字段不存在，则添加字段
-- ALTER TABLE `hq_countersign` 
-- ADD COLUMN `operator_org` BIGINT(20) DEFAULT 0 COMMENT '经办方（0:学校方、1:施工方、2:监理方）' 
-- AFTER `contract_url`;

-- 确保现有数据的operator_org字段有值
UPDATE `hq_countersign` SET `operator_org` = 0 WHERE `operator_org` IS NULL;
