package lzpu.logistics.hq.service.impl;

import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.common.utils.PageUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.StringUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqUserUnit;
import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.DeptVO;
import lzpu.logistics.hq.domain.vo.PostVO;
import lzpu.logistics.hq.domain.vo.UserVO;
import lzpu.logistics.hq.mapper.HqUserMapper;
import lzpu.logistics.hq.mapper.HqUserUnitMapper;
import lzpu.logistics.hq.service.IHqUserService;
import lzpu.logistics.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HqUserServiceImpl implements IHqUserService {
    @Autowired
    private ISysUserService userService;
    @Autowired
    private HqUserUnitMapper userUnitMapper;
    @Autowired
    private HqUserMapper userMapper;


    @Override
    public List<UserVO> getUserList(UserVO userVo) {
        PageUtils.startPage();
        if (userVo.getUserId() != null) return userMapper.selectUserById(userVo.getUserId());
        return userMapper.selectUserList(userVo);
    }

    @Override
    public int addUser(UserVO userVo) {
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
    public int editUser(UserVO userVo) {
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
        if (userVo.getUnitIds() != null) {
            userUnitMapper.deleteByUserId(user.getUserId());
            relatedUnits(userVo, user);
        }
        return userService.updateUser(user);
    }

    @Override
    public int resetPassword(UserVO userVo) {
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
        for (Long userId : userIds) {
            SysUser sysUser = userService.selectUserById(userId);
            if (!Objects.equals(sysUser.getCreateBy(), SecurityUtils.getUsername()))
                throw new IllegalArgumentException("无权限删除该用户");
        }
        int i = userUnitMapper.deleteByUserIds(userIds);
        if (i == 0) {
            throw new IllegalStateException("用户关联单位删除失败");
        }
        return userService.deleteUserByIds(userIds);
    }

    private void relatedUnits(UserVO userVo, SysUser user) {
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

    @Override
    public List<UserVO> getUsersByDeptOrPost(DeptPostDTO deptPostDTO) {
        return userMapper.getUsersByDeptOrPost(deptPostDTO);
    }

    @Override
    public List<DeptVO> getAllDeptHierarchy() {
        // 查询所有部门
        List<DeptVO> deptList = userMapper.getAllDeptHierarchy();

        // 用来存储部门的树形结构
        List<DeptVO> result = new ArrayList<>();

        // 用一个 Map 按照 deptId 存储所有部门
        Map<Long, DeptVO> deptMap = new HashMap<>();

        // 遍历所有部门，按部门 ID 填充 deptMap
        for (DeptVO dept : deptList) {
            deptMap.put(dept.getDeptId(), dept);
        }

        // 组装部门的树形结构
        for (DeptVO dept : deptList) {
            if (dept.getParentId() == 0) {
                // 根部门，加入结果列表
                result.add(dept);
            } else {
                // 获取父部门，并将当前部门加入父部门的 children 列表
                DeptVO parentDept = deptMap.get(dept.getParentId());
                if (parentDept != null) {
                    if (parentDept.getChildren() == null) {
                        parentDept.setChildren(new ArrayList<>());
                    }
                    parentDept.getChildren().add(dept);
                }
            }
        }

        return result;  // 返回根部门及其子部门
    }


    @Override
    public List<PostVO> getAllPosts() {
        return userMapper.getAllPosts();
    }

    @Override
    public List<PostVO> getPostsByUserIds(List<Long> userIds) {
        return userMapper.getPostsByUserIds(userIds);
    }
}

