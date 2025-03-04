package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.DeptVO;
import lzpu.logistics.hq.domain.vo.PostVO;
import lzpu.logistics.hq.domain.vo.UserVO;

import java.util.List;
import java.util.Map;

public interface IHqUserService {
    List<UserVO> getUserList(UserVO userVo);

    int addUser(UserVO userVo);

    int editUser(UserVO userVo);

    int resetPassword(UserVO userVo);

    int changePassword(Map<String, Object> map, Long userId);

    int deleteUsers(Long[] userIds);

    List<UserVO> getUsersByDeptOrPost(DeptPostDTO deptPostDTO);

    List<DeptVO> getAllDeptHierarchy();

    List<PostVO> getAllPosts();

    //根据userId列表批量查找岗位
    List<PostVO> getPostsByUserIds(List<Long> userIds);


}

