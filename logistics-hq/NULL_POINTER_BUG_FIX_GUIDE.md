# NullPointerException Bug 修复指南

## 🐛 问题描述
```
java.lang.NullPointerException: Cannot invoke "lzpu.logistics.hq.domain.HqProjects.setStatus(java.lang.Long)" because "project" is null
at lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.toBeFinished(HqShigoongApprServiceImpl.java:169)
```

## 🔍 问题分析

### 错误位置
- **文件**: `HqShigoongApprServiceImpl.java`
- **方法**: `toBeFinished(String pjtNumber)`
- **行号**: 169

### 根本原因
1. **查询结果为空**: `hqProjectsMapper.selectOne()` 根据项目编号(`pjtNumber`)查询，但没有找到对应的项目记录
2. **缺少空值检查**: 代码直接使用查询结果，没有检查是否为null
3. **直接调用方法**: 在null对象上调用 `setStatus(5L)` 方法导致NullPointerException

### 可能的触发场景
- 传入了不存在的项目编号
- 项目已被删除但前端仍然尝试操作
- 数据库连接问题导致查询失败

## ✅ 修复方案

### 1. 添加空值检查和异常处理 (已完成)
**文件**: `HqShigoongApprServiceImpl.java`
```java
@Override
public HqProjects toBeFinished(String pjtNumber) {
    HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>()
            .eq(HqProjects::getPjtNumber, pjtNumber));
    
    // 添加空值检查
    if (project == null) {
        throw new ServiceException("项目不存在，项目编号：" + pjtNumber);
    }
    
    project.setStatus(5L);
    hqProjectsMapper.updateById(project);

    // 发布领域事件
    eventPublisher.publishEvent(new ProjectFinishedEvent(this, project));

    return project;
}
```

### 2. 添加必要的导入 (已完成)
```java
import lzpu.logistics.common.exception.ServiceException;
```

## 🚀 修复效果

### Before (修复前)
- ❌ 项目不存在时直接抛出NullPointerException
- ❌ 错误信息不明确，难以定位问题
- ❌ 用户体验差，无法知道具体原因

### After (修复后)  
- ✅ 优雅处理项目不存在的情况
- ✅ 抛出明确的业务异常 `ServiceException`
- ✅ 错误信息包含具体的项目编号，便于排查
- ✅ 符合防御式编程原则

## 🔧 技术细节

### 异常类型变更
- **原来**: `NullPointerException` (系统异常)
- **现在**: `ServiceException` (业务异常)

### 错误处理流程
1. 查询项目记录
2. 检查查询结果是否为null
3. 如果为null，抛出包含项目编号的ServiceException
4. 如果不为null，继续正常的业务流程

### 全局异常处理
项目中的 `GlobalExceptionHandler` 会捕获 `ServiceException` 并返回标准的错误响应格式给前端。

## 📋 相关文件
- 修复文件: `HqShigoongApprServiceImpl.java`
- 异常类: `ServiceException.java`
- 全局异常处理: `GlobalExceptionHandler.java`

## ⚠️ 注意事项
1. **数据完整性**: 确保项目编号的准确性
2. **前端处理**: 前端应该处理这种业务异常并给用户友好提示
3. **日志记录**: 异常会被全局异常处理器记录，便于监控和排查

## 🎯 验证方法
1. 使用不存在的项目编号调用 `/hq/appr/toBeFinished` 接口
2. 应该返回错误信息而不是500内部服务器错误
3. 日志中应该记录ServiceException而不是NullPointerException

