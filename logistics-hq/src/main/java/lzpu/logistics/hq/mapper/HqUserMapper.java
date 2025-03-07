package lzpu.logistics.hq.mapper;

import lzpu.logistics.hq.domain.dto.DeptPostDTO;
import lzpu.logistics.hq.domain.vo.DeptVO;
import lzpu.logistics.hq.domain.vo.PostVO;
import lzpu.logistics.hq.domain.vo.UserVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface HqUserMapper {
    List<UserVO> selectUserList(UserVO userVo);

    List<UserVO> selectUserById(Long userId);

    List<UserVO> getUsersByDeptOrPost(DeptPostDTO deptPostDTO);

    List<DeptVO> getAllDeptHierarchy();

    List<PostVO> getAllPosts();

    List<PostVO> getPostsByUserIds(@Param("userIds") List<Long> userIds);
}
