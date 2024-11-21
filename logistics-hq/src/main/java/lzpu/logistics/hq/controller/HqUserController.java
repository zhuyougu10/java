package lzpu.logistics.hq.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.core.page.TableDataInfo;
import lzpu.logistics.hq.domain.vo.UserVo;
import lzpu.logistics.hq.service.IHqUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/hq/user")
@Api(tags = "用户管理")
public class HqUserController extends BaseController {
    @Autowired
    private IHqUserService hqUserService;

    @GetMapping("/list")
//    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "获取用户列表", notes = "根据查询条件获取用户列表")
    public TableDataInfo userList(@ApiParam(value = "用户查询条件") UserVo userVo) {
        List<UserVo> userVos = hqUserService.getUserList(userVo);
        return getDataTable(userVos);
    }

    @PostMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "新增用户", notes = "新增一个用户")
    public AjaxResult add(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
        return toAjax(hqUserService.addUser(userVo));
    }

    @PutMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "修改用户", notes = "修改一个用户的信息")
    public AjaxResult edit(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
        return toAjax(hqUserService.editUser(userVo));
    }

    @PutMapping("/resetPwd")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "重置用户密码", notes = "重置指定用户的密码")
    public AjaxResult resetPwd(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
        return toAjax(hqUserService.resetPassword(userVo));
    }

    @PutMapping("/changePassword")
    @ApiOperation(value = "修改当前用户密码",notes = "{\"oldPassword\": \"旧密码\", \"newPassword\": \"新密码\"}")
    public AjaxResult changePassword(@ApiParam(value = "{\"oldPassword\": \"旧密码\", \"newPassword\": \"新密码\"}") @RequestBody Map<String, Object> map) {
        return toAjax(hqUserService.changePassword(map, getUserId()));
    }

    @DeleteMapping("/{userIds}")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "删除用户", notes = "根据用户ID删除用户")
    public AjaxResult remove(@ApiParam(value = "用户ID数组") @PathVariable Long[] userIds) {
        return toAjax(hqUserService.deleteUsers(userIds));
    }
}


