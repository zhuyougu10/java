# JSON参数解析Bug修复指南

## 🐛 问题描述
```
ServiceException: 项目不存在，项目编号：{"pjtNumber":"SW202500012"}
```

## 🔍 问题分析

### 错误现象
- 前端发送JSON：`{"pjtNumber":"SW202500012"}`
- 后端接收到的参数：`"{"pjtNumber":"SW202500012"}"`（整个JSON字符串）
- 数据库查询项目编号：`{"pjtNumber":"SW202500012"}` ❌

### 根本原因
**参数绑定方式错误**：
```java
// 错误的绑定方式
public R toBeFinished(@RequestBody String pjtNumber) {
    // pjtNumber 接收到的是整个JSON字符串，而不是其中的值
}
```

### 参数解析流程
```
前端JSON请求: {"pjtNumber":"SW202500012"}
        ↓
@RequestBody String pjtNumber
        ↓
pjtNumber = "{"pjtNumber":"SW202500012"}"  ❌ 错误的字符串
        ↓
数据库查询失败
```

## ✅ 修复方案

### 1. 创建DTO类 (已完成)
**文件**: `ProjectFinishedDto.java`
```java
@Data
@ApiModel(value = "ProjectFinishedDto", description = "项目完工参数")
public class ProjectFinishedDto {

    @NotBlank(message = "项目编号不能为空")
    @ApiModelProperty(value = "项目编号", required = true, example = "SW202500012")
    private String pjtNumber;
}
```

### 2. 更新控制器方法 (已完成)
**文件**: `HqShigoongApprController.java`
```java
// 修复前
public R toBeFinished(@RequestBody String pjtNumber) {
    // 接收到整个JSON字符串
}

// 修复后
public R toBeFinished(@Valid @RequestBody ProjectFinishedDto dto) {
    return R.toAjax(hqShigoongApprService.toBeFinished(dto.getPjtNumber()));
    // 正确提取项目编号
}
```

### 3. 添加必要导入 (已完成)
```java
import lzpu.logistics.hq.domain.dto.ProjectFinishedDto;
import javax.validation.Valid;
```

## 🚀 修复效果

### 修复前的参数流
```
JSON: {"pjtNumber":"SW202500012"}
  ↓ @RequestBody String
pjtNumber = "{"pjtNumber":"SW202500012"}"  ❌
  ↓
查询项目编号: {"pjtNumber":"SW202500012"}  ❌ 找不到
```

### 修复后的参数流
```
JSON: {"pjtNumber":"SW202500012"}
  ↓ @RequestBody ProjectFinishedDto
dto.pjtNumber = "SW202500012"  ✅
  ↓
查询项目编号: SW202500012  ✅ 正确查询
```

## 🔧 技术原理

### Spring MVC参数绑定
1. **@RequestBody String**: 将整个请求体作为字符串
2. **@RequestBody DTO**: 将JSON反序列化为Java对象
3. **@Valid**: 触发Bean Validation验证

### JSON反序列化
```java
// 请求体JSON
{"pjtNumber":"SW202500012"}

// 自动映射到DTO对象
ProjectFinishedDto dto = new ProjectFinishedDto();
dto.setPjtNumber("SW202500012");  // ✅ 正确提取
```

## 📋 接口规范

### 请求格式
```
POST /hq/appr/toBeFinished
Content-Type: application/json

{
    "pjtNumber": "SW202500012"
}
```

### 响应格式
```json
// 成功
{
    "code": 200,
    "msg": "操作成功",
    "data": { ... }
}

// 参数校验失败
{
    "code": 500,
    "msg": "项目编号不能为空"
}

// 业务异常
{
    "code": 500,
    "msg": "项目不存在，项目编号：SW202500012"
}
```

## 🎯 优势对比

### 使用DTO的优势
- ✅ **参数解析正确**: 自动JSON反序列化
- ✅ **类型安全**: 编译期检查
- ✅ **参数校验**: `@Valid` + Bean Validation
- ✅ **可扩展性**: 轻松添加新字段
- ✅ **文档生成**: Swagger自动生成API文档

### 直接使用String的问题
- ❌ **参数混淆**: 接收整个JSON字符串
- ❌ **手动解析**: 需要手动解析JSON
- ❌ **类型不安全**: 运行时错误
- ❌ **难以维护**: 参数变化时需要修改多处

## 📝 相关文件
- DTO类: `ProjectFinishedDto.java`
- 控制器: `HqShigoongApprController.java`
- 服务层: `HqShigoongApprServiceImpl.java`

## ⚠️ 注意事项
1. **前端配合**: 确保前端发送的JSON格式正确
2. **Content-Type**: 必须是 `application/json`
3. **参数校验**: `@Valid` 会自动触发校验，无需手动检查
4. **错误处理**: 全局异常处理器会处理校验失败的情况

现在接口应该可以正确解析JSON参数了！🎉

