package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.vo.UserVo;

import java.util.List;
import java.util.Map;

public interface IHqUserService {
    List<UserVo> getUserList(UserVo userVo);

    int addUser(UserVo userVo);

    int editUser(UserVo userVo);

    int resetPassword(UserVo userVo);

    int changePassword(Map<String, Object> map, Long userId);

    int deleteUsers(Long[] userIds);
}

