# 数据库修复指南

## 问题描述
运行时出现以下错误：
```
Unknown column 'del_flag' in 'field list'
```

## 原因
- 监控功能的实体类继承了 `BaseEntity`，包含逻辑删除字段 `del_flag`
- 但数据库表中缺少此字段，导致MyBatis Plus查询失败

## 修复步骤

### 情况1：表还未创建
直接执行更新后的建表脚本：
```sql
-- 执行 logistics-java/logistics-hq/src/main/resources/sql/monitoring_tables.sql
```

### 情况2：表已存在
执行修复脚本添加缺失字段：
```sql
-- 执行 logistics-java/logistics-hq/src/main/resources/sql/fix_monitoring_tables.sql
```

## 修复内容
为以下两个表添加 `del_flag` 字段：
- `hq_project_monitoring` - 项目监控设置表
- `hq_monitoring_appeal` - 监控申诉表

字段定义：
```sql
`del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）'
```

## 验证修复
修复后重新启动应用，访问 `/hq/projects/list` 接口应该正常工作。

## 注意事项
- `del_flag='0'` 表示记录存在（正常状态）
- `del_flag='2'` 表示记录已逻辑删除
- MyBatis Plus会自动在查询时添加 `WHERE del_flag='0'` 条件
