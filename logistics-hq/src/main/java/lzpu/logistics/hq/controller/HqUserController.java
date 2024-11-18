   package lzpu.logistics.hq.controller;

   import io.swagger.annotations.Api;
   import io.swagger.annotations.ApiOperation;
   import io.swagger.annotations.ApiParam;
   import lzpu.logistics.common.core.controller.BaseController;
   import lzpu.logistics.common.core.domain.AjaxResult;
   import lzpu.logistics.common.core.domain.entity.SysUser;
   import lzpu.logistics.common.core.page.TableDataInfo;
   import lzpu.logistics.common.utils.SecurityUtils;
   import lzpu.logistics.common.utils.StringUtils;
   import lzpu.logistics.common.utils.bean.BeanUtils;
   import lzpu.logistics.hq.domain.vo.UserVo;
   import lzpu.logistics.system.service.ISysUserService;
   import org.springframework.beans.factory.annotation.Autowired;
   import org.springframework.security.access.prepost.PreAuthorize;
   import org.springframework.web.bind.annotation.*;

   import java.util.List;
   import java.util.Map;

   @RestController
   @RequestMapping("/hq/user")
   @Api(tags = "总部用户管理控制器")
   public class HqUserController extends BaseController {
       @Autowired
       private ISysUserService userService;

       @GetMapping("/list")
       @PreAuthorize("@ss.hasAnyRoles('school')")
       @ApiOperation(value = "获取用户列表", notes = "根据查询条件获取用户列表")
       public TableDataInfo UserList(@ApiParam(value = "用户查询条件") UserVo userVo) {
           SysUser sysUser = new SysUser();
           BeanUtils.copyBeanProp(sysUser, userVo);
           startPage();
           List<SysUser> sysUsers = userService.selectUserList(sysUser);
           List<UserVo> userVos = BeanUtils.copyList(sysUsers, UserVo.class);
           return getDataTable(userVos);
       }

       @PostMapping
       @PreAuthorize("@ss.hasAnyRoles('school')")
       @ApiOperation(value = "新增用户", notes = "新增一个用户")
       public AjaxResult add(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
           SysUser user = new SysUser();
           BeanUtils.copyBeanProp(user, userVo);
           if (!userService.checkUserNameUnique(user)) {
               return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
           } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
               return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
           }
           user.setCreateBy(getUsername());
           user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
           return toAjax(userService.insertUser(user));
       }

       @PutMapping
       @PreAuthorize("@ss.hasAnyRoles('school')")
       @ApiOperation(value = "修改用户", notes = "修改一个用户的信息")
       public AjaxResult edit(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
           SysUser user = new SysUser();
           BeanUtils.copyBeanProp(user, userVo);
           userService.checkUserAllowed(user);
           if (!userService.checkUserNameUnique(user)) {
               return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
           } else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
               return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
           }
           user.setUpdateBy(getUsername());
           return toAjax(userService.updateUser(user));
       }

       @PutMapping("/resetPwd")
       @PreAuthorize("@ss.hasAnyRoles('school')")
       @ApiOperation(value = "重置用户密码", notes = "重置指定用户的密码")
       public AjaxResult resetPwd(@ApiParam(value = "用户信息") @RequestBody UserVo userVo) {
           SysUser user = new SysUser();
           user.setUserId(userVo.getUserId());
           user.setPassword(SecurityUtils.encryptPassword(userVo.getPassword()));
           return toAjax(userService.resetPwd(user));
       }

    @PutMapping("/changePassword")
@ApiOperation(value = "修改当前用户密码")
public AjaxResult changePassword(@ApiParam(value = "{\"oldPassword\": \"旧密码\", \"newPassword\": \"新密码\"}") @RequestBody Map<String, Object> map) {
    String oldPassword = (String) map.get("oldPassword");
    String newPassword = (String) map.get("newPassword");
    SysUser user = userService.selectUserById(getUserId());
    if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
        return error("修改密码失败，旧密码错误");
    }
    if (SecurityUtils.matchesPassword(newPassword, user.getPassword())) {
        return error("新密码不能与旧密码相同");
    }
    newPassword = SecurityUtils.encryptPassword(newPassword);
    user.setPassword(newPassword);
    return toAjax(userService.resetPwd(user));
}


       @DeleteMapping("/{userIds}")
       @PreAuthorize("@ss.hasAnyRoles('school')")
       @ApiOperation(value = "删除用户", notes = "根据用户ID删除用户")
       public AjaxResult remove(@ApiParam(value = "用户ID数组") @PathVariable Long[] userIds) {
           return toAjax(userService.deleteUserByIds(userIds));
       }
   }
