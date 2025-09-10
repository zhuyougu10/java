# 项目监控功能后端接口文档

## 功能概述

本次开发完成了完整的项目监控功能后端接口，实现了对项目各环节的时间监控、超时提醒、申诉审批等完整流程。

## 核心组件

### 1. 实体类 (Domain)
- **HqProjectMonitoring**: 项目监控设置实体
- **HqMonitoringAppeal**: 监控申诉实体

### 2. 数据传输对象 (DTO)
- **MonitoringSettingsDto**: 监控设置数据传输对象
- **MonitoringAppealDto**: 监控申诉数据传输对象  
- **AppealApprovalDto**: 申诉审批数据传输对象

### 3. 视图对象 (VO)
- **MonitoringStatusVo**: 监控状态视图对象
- **MonitoringListVo**: 监控列表视图对象

### 4. 控制器 (Controller)
- **HqMonitoringController**: 监控功能RESTful API控制器

### 5. 服务层 (Service)
- **IHqMonitoringService**: 监控服务接口
- **HqMonitoringServiceImpl**: 监控服务实现

### 6. 数据访问层 (Mapper)
- **HqProjectMonitoringMapper**: 项目监控映射器
- **HqMonitoringAppealMapper**: 监控申诉映射器

### 7. WebSocket推送
- **MonitoringMessageSender**: 监控消息推送服务

### 8. 定时任务
- **MonitoringScheduler**: 监控定时任务调度器

## API接口列表

### 监控设置接口
- `GET /monitoring/projects/{projectId}/monitoring-settings` - 获取监控设置
- `POST /monitoring/projects/{projectId}/monitoring-settings` - 保存监控设置

### 监控列表接口
- `GET /monitoring/list` - 获取监控列表（支持角色权限区分）

### 申诉管理接口
- `POST /monitoring/appeal` - 提交申诉
- `POST /monitoring/appeals/{appealId}/approve` - 同意申诉
- `POST /monitoring/appeals/{appealId}/reject` - 驳回申诉

### 时间管理接口
- `PUT /monitoring/{monitoringId}/update-date` - 修改计划完成时间
- `DELETE /monitoring/{ids}` - 删除监控设置

### 项目列表接口增强
- `GET /hq/projects/list` - 项目列表（已增加monitoringStatus字段）
- `GET /hq/projects/IndexList` - 首页项目列表（已增加监控状态）

## 数据库表结构

### hq_project_monitoring (项目监控设置表)
- 支持多节点、多时间点监控
- 记录计划时间、实际时间、监控状态、超时次数等

### hq_monitoring_appeal (监控申诉表)  
- 记录申诉理由、审批结果、新的计划时间等
- 支持完整的申诉审批流程

## WebSocket实时通信

### 订阅地址
- `/user/queue/monitoring` - 用户个人消息队列
- `/topic/monitoring/chiefs` - 科长角色广播消息

### 消息类型
- `APPEAL_SUBMITTED` - 申诉提交通知
- `APPEAL_RESULT` - 申诉审批结果通知  
- `URGENT_REMINDER` - 紧急提醒消息
- `PLANNED_DATE_UPDATED` - 计划时间修改通知

## 定时任务

### 监控状态更新
- 执行频率：每小时一次
- 功能：自动更新监控状态（按时完成、超时完成、逾期未完成等）

### 监控提醒检查
- 执行频率：每天上午9点
- 功能：检查剩余时间小于3天的监控项，发送紧急提醒

## 权限控制

### 科长权限 (school角色)
- 查看所有监控项目
- 设置和修改监控配置
- 审批申诉
- 直接修改计划完成时间

### 干事权限 (其他角色)
- 仅查看负责的项目监控
- 提交超时申诉
- 查看申诉审批结果

## 业务逻辑

### 监控状态判断
- **notStarted**: 未开始
- **inProgress**: 进行中（未超时）
- **onTimeComplete**: 按时完成
- **timeoutComplete**: 超时完成  
- **overdue**: 逾期未完成

### 申诉流程
1. 干事发现超时可提交申诉
2. 科长审批申诉（同意/驳回）
3. 同意未完成环节需设置新的计划时间
4. 支持多次申诉

### 超时计数
- 重新设置计划时间后再次超时会累计计数
- 用于统计项目环节的历史超时情况

## 部署说明

1. 执行SQL脚本创建相关数据表：`monitoring_tables.sql`
2. 确保WebSocket配置正常工作
3. 检查定时任务调度配置
4. 配置相关权限标识

## 注意事项

1. 所有接口都有适当的权限验证
2. WebSocket消息推送异常会记录日志但不影响主要业务
3. 定时任务执行异常会记录日志便于排查
4. 支持事务回滚确保数据一致性
5. 监控状态计算逻辑可根据业务需求调整

## 测试建议

1. 测试不同角色的权限区分
2. 测试监控设置的多节点配置
3. 测试申诉流程的完整性
4. 测试WebSocket消息推送
5. 测试定时任务的执行效果
