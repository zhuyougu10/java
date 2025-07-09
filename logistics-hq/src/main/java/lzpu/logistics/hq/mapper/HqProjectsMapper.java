package lzpu.logistics.hq.mapper;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqProjects;
import org.apache.ibatis.annotations.Param;

/**
 * 项目信息Mapper接口
 *
 * @author lgt
 * @date 2024-11-20
 */
public interface HqProjectsMapper extends BaseMapper<HqProjects> {
    /**
     * 查询项目信息
     *
     * @param id 项目信息主键
     * @return 项目信息
     */
    public HqProjects selectHqProjectsById(Long id);

    /**
     * 查询项目信息列表
     *
     * @param hqProjects 项目信息
     * @return 项目信息集合
     */
    public List<HqProjects> selectHqProjectsList(HqProjects hqProjects);

    /**
     * 新增项目信息
     *
     * @param hqProjects 项目信息
     * @return 结果
     */
    public int insertHqProjects(HqProjects hqProjects);

    /**
     * 修改项目信息
     *
     * @param hqProjects 项目信息
     * @return 结果
     */
    public int updateHqProjects(HqProjects hqProjects);

    /**
     * 查询指定前缀的最高项目编号
     * @param hqProjects 查询条件
     * @return 最高项目编号
     */
    public String selectMaxPjtNumber(HqProjects hqProjects);

    /**
     * 删除项目信息
     *
     * @param id 项目信息主键
     * @return 结果
     */
    public int deleteHqProjectsById(Long id);

    /**
     * 批量删除项目信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqProjectsByIds(Long[] ids);

    long getNextSequence(String prefixYear);

    Map<String, Long> selectCountMap(@Param("startTime") Integer startTime, @Param("endTime") Integer endTime);
}
