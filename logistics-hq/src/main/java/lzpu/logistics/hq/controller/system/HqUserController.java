package lzpu.logistics.hq.controller.system;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.page.TableDataInfo;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.dto.UserDTO;
import lzpu.logistics.hq.domain.vo.DeptVO;
import lzpu.logistics.hq.domain.vo.PostVO;
import lzpu.logistics.hq.domain.vo.UserVO;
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
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "获取用户列表", notes = "根据查询条件获取用户列表")
    public TableDataInfo<UserVO> userList(@ApiParam(value = "用户查询条件") UserDTO userDTO) {
        UserVO userVo = new UserVO();
        BeanUtils.copyBeanProp(userVo, userDTO);
        return getDataTable(hqUserService.getUserList(userVo));
    }

    @PostMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "新增用户", notes = "新增一个用户")
    public R add(@ApiParam(value = "用户信息") @RequestBody UserVO userVo) {
        return R.toAjax(hqUserService.addUser(userVo));
    }

    @PutMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "修改用户", notes = "修改一个用户的信息")
    public R edit(@ApiParam(value = "用户信息") @RequestBody UserVO userVo) {
        return R.toAjax(hqUserService.editUser(userVo));
    }

    @PutMapping("/resetPwd")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "重置用户密码", notes = "重置指定用户的密码")
    public R resetPwd(@ApiParam(value = "用户信息") @RequestBody UserVO userVo) {
        return R.toAjax(hqUserService.resetPassword(userVo));
    }

    @PutMapping("/changePassword")
    @ApiOperation(value = "修改当前用户密码", notes = "{\"oldPassword\": \"旧密码\", \"newPassword\": \"新密码\"}")
    public R changePassword(@ApiParam(value = "{\"oldPassword\": \"旧密码\", \"newPassword\": \"新密码\"}") @RequestBody Map<String, Object> map) {
        return R.toAjax(hqUserService.changePassword(map, getUserId()));
    }

    @DeleteMapping("/{userIds}")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "删除用户", notes = "根据用户ID删除用户")
    public R remove(@ApiParam(value = "用户ID数组") @PathVariable Long[] userIds) {
        return R.toAjax(hqUserService.deleteUsers(userIds));
    }

    @GetMapping("/deptOrPost")
    @ApiOperation(value = "根据部门或岗位查询用户", notes = "根据部门或岗位查询用户")
    public R<List<UserVO>> getUsersByDeptOrPost(DeptPostDTO deptPostDTO) {
        return R.ok(hqUserService.getUsersByDeptOrPost(deptPostDTO));
    }

    @GetMapping("/allDept")
    @ApiOperation(value = "获取所有部门", notes = "获取所有部门")
    public R<List<DeptVO>> getAllDeptHierarchy() {
        return R.ok(hqUserService.getAllDeptHierarchy());
    }

    @GetMapping("/allPost")
    @ApiOperation(value = "获取所有岗位", notes = "获取所有岗位")
    public R<List<PostVO>> getAllPosts() {
        return R.ok(hqUserService.getAllPosts());
    }



}


