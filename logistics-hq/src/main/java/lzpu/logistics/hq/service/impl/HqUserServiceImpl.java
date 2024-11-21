package lzpu.logistics.hq.service.impl;

import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.common.utils.PageUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.StringUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqUserUnit;
import lzpu.logistics.hq.domain.vo.UserVo;
import lzpu.logistics.hq.mapper.HqUserUnitMapper;
import lzpu.logistics.hq.service.IHqUserService;
import lzpu.logistics.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class HqUserServiceImpl implements IHqUserService {
    @Autowired
    private ISysUserService userService;
    @Autowired
    private HqUserUnitMapper userUnitMapper;

    @Override
    public List<UserVo> getUserList(UserVo userVo) {
        boolean school = SecurityUtils.hasRole("school");
        System.out.println(school);
        SysUser sysUser = new SysUser();
        BeanUtils.copyBeanProp(sysUser, userVo);
        PageUtils.startPage();
        List<SysUser> sysUsers = userService.selectUserList(sysUser);
        List<UserVo> userVos = BeanUtils.copyList(sysUsers, UserVo.class);
        for (UserVo vo : userVos) {
            vo.setUnits(userUnitMapper.selectUserUnitList(vo.getUserId()));
        }
        return userVos;
    }

    @Override
    public int addUser(UserVo userVo) {
        SysUser user = new SysUser();
        BeanUtils.copyBeanProp(user, userVo);
        user.setRoleIds(new Long[]{userVo.getRoleId()});
        if (!userService.checkUserNameUnique(user)) {
            throw new IllegalArgumentException("登录账号已存在");
        }
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
            throw new IllegalArgumentException("手机号码已存在");
        }
        user.setCreateBy(SecurityUtils.getUsername());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        int i = userService.insertUser(user);
        relatedUnits(userVo, user);
        return i;
    }

    @Override
    public int editUser(UserVo userVo) {
        SysUser user = new SysUser();
        BeanUtils.copyBeanProp(user, userVo);
        user.setRoleIds(new Long[]{userVo.getRoleId()});
        userService.checkUserAllowed(user);

        if (!userService.checkUserNameUnique(user)) {
            throw new IllegalArgumentException("登录账号已存在");
        }
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
            throw new IllegalArgumentException("手机号码已存在");
        }
        user.setUpdateBy(SecurityUtils.getUsername());
        if (userVo.getUnitIds()!=null){
            userUnitMapper.deleteByUserId(user.getUserId());
            relatedUnits(userVo, user);
        }
        return userService.updateUser(user);
    }

    @Override
    public int resetPassword(UserVo userVo) {
        SysUser user = new SysUser();
        user.setUserId(userVo.getUserId());
        user.setPassword(SecurityUtils.encryptPassword(userVo.getPassword()));
        return userService.resetPwd(user);
    }

    @Override
    public int changePassword(Map<String, Object> map, Long userId) {
        String oldPassword = (String) map.get("oldPassword");
        String newPassword = (String) map.get("newPassword");

        SysUser user = userService.selectUserById(userId);
        if (!SecurityUtils.matchesPassword(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, user.getPassword())) {
            throw new IllegalArgumentException("新密码不能与旧密码相同");
        }
        user.setPassword(SecurityUtils.encryptPassword(newPassword));
        return userService.resetPwd(user);
    }

    @Override
    public int deleteUsers(Long[] userIds) {
        int i = userUnitMapper.deleteByUserIds(userIds);
        if (i == 0) {
            throw new IllegalStateException("用户关联单位删除失败");
        }
        return userService.deleteUserByIds(userIds);
    }

   private void relatedUnits(UserVo userVo, SysUser user) {
    Long[] unitIds = userVo.getUnitIds();
    if (unitIds == null || unitIds.length == 0) {
        throw new IllegalArgumentException("单位ID列表不能为空");
    }
       System.out.println(user);

    List<HqUserUnit> unitList = new ArrayList<>();
    for (Long unitId : unitIds) {
        HqUserUnit unit = new HqUserUnit();
        unit.setUserId(user.getUserId());
        unit.setUnitId(unitId);
        unitList.add(unit);
    }

    if (userUnitMapper.insertBatch(unitList) < 1) {
        throw new IllegalStateException("单位添加失败");
    }
}

}

