# 参数绑定Bug修复指南

## 🐛 问题描述
```
项目不存在，项目编号：null
lzpu.logistics.common.exception.ServiceException: 项目不存在，项目编号：null
at lzpu.logistics.hq.service.impl.HqShigoongApprServiceImpl.toBeFinished(HqShigoongApprServiceImpl.java:172)
at lzpu.logistics.hq.controller.project.HqShigoongApprController.toBeFinished(HqShigoongApprController.java:106)
```

## 🔍 问题分析

### 错误位置
- **控制器**: `HqShigoongApprController.java`
- **方法**: `toBeFinished(String pjtNumber)`
- **接口**: `POST /hq/appr/toBeFinished`

### 根本原因
1. **参数绑定问题**: POST请求的参数 `pjtNumber` 没有使用正确的注解进行绑定
2. **缺少参数校验**: 控制器层没有验证参数是否为空
3. **Spring参数解析**: 没有 `@RequestParam` 注解，Spring无法正确解析POST请求中的参数

### 参数传递流程
```
前端POST请求 -> Spring MVC参数解析 -> 控制器方法 -> 服务层方法
                    ❌ 解析失败          null参数传递
```

## ✅ 修复方案

### 1. 添加参数绑定注解 (已完成)
**文件**: `HqShigoongApprController.java`
```java
// 修复前
public R toBeFinished(String pjtNumber) {
    return R.toAjax(hqShigoongApprService.toBeFinished(pjtNumber));
}

// 修复后  
public R toBeFinished(@RequestParam("pjtNumber") String pjtNumber) {
    if (pjtNumber == null || pjtNumber.trim().isEmpty()) {
        return R.error("项目编号不能为空");
    }
    return R.toAjax(hqShigoongApprService.toBeFinished(pjtNumber));
}
```

### 2. 添加必要导入 (已完成)
```java
import org.springframework.web.bind.annotation.RequestParam;
```

### 3. 添加参数校验 (已完成)
- 检查 `pjtNumber` 是否为 `null`
- 检查 `pjtNumber` 是否为空字符串
- 提前返回友好的错误信息

## 🚀 修复效果

### Before (修复前)
- ❌ POST参数无法正确绑定，传入null
- ❌ 业务层抛出 "项目编号：null" 的异常
- ❌ 错误信息不够友好

### After (修复后)
- ✅ 使用 `@RequestParam` 正确绑定POST参数
- ✅ 控制器层提前校验参数
- ✅ 返回明确的 "项目编号不能为空" 错误信息
- ✅ 避免不必要的数据库查询

## 🔧 技术细节

### Spring MVC参数绑定
1. **GET请求**: URL参数可以自动绑定到方法参数
2. **POST请求**: 需要明确指定参数来源
   - `@RequestParam`: 来自请求参数
   - `@RequestBody`: 来自请求体
   - `@PathVariable`: 来自URL路径

### 参数校验层次
```
控制器层校验 -> 服务层校验 -> 数据层操作
    ✅              ✅           避免不必要调用
```

## 📋 接口调用示例

### 正确的调用方式
```javascript
// 前端调用示例
fetch('/hq/appr/toBeFinished', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
    },
    body: 'pjtNumber=PJT-001'
})

// 或者使用FormData
const formData = new FormData();
formData.append('pjtNumber', 'PJT-001');
fetch('/hq/appr/toBeFinished', {
    method: 'POST',
    body: formData
})
```

## 📝 相关文件
- 控制器: `HqShigoongApprController.java`
- 服务层: `HqShigoongApprServiceImpl.java`
- 异常处理: `GlobalExceptionHandler.java`

## ⚠️ 注意事项
1. **参数命名**: `@RequestParam("pjtNumber")` 中的名称必须与前端传递的参数名一致
2. **必填参数**: `@RequestParam` 默认required=true，如果参数不存在会抛出异常
3. **前端配合**: 前端需要使用正确的Content-Type和参数格式

## 🎯 验证方法
1. 使用正确的项目编号调用接口，应该正常工作
2. 不传递pjtNumber参数，应该返回"项目编号不能为空"
3. 传递不存在的项目编号，应该返回"项目不存在，项目编号：XXX"

