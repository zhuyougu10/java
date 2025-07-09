package lzpu.logistics.hq.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.domain.dto.PackDTO;
import lzpu.logistics.hq.domain.vo.ReportVO;

import javax.servlet.http.HttpServletResponse;

/**
 * 项目信息Service接口
 *
 * @author lgt
 * @date 2024-11-20
 */
public interface IHqProjectsService {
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
     * @param addProjectsDTO 项目信息
     * @return 结果
     */
    public HqProjects insertHqProjects(AddProjectsDTO addProjectsDTO);

    /**
     * 修改项目信息
     *
     * @param addProjectsDTO 项目信息
     * @return 结果
     */
    public int updateHqProjects(AddProjectsDTO addProjectsDTO);

    /**
     * 批量删除项目信息
     *
     * @param ids 需要删除的项目信息主键集合
     * @return 结果
     */
    public int deleteHqProjectsByIds(Long[] ids);

    /**
     * 删除项目信息信息
     *
     * @param id 项目信息主键
     * @return 结果
     */
    public int deleteHqProjectsById(Long id);

    List<ReportVO> listByStartTime(Integer startTime);

    void downloadZip(String pjtNumber, HttpServletResponse response);

    Map<String, Long> getFinishedCount(Integer startTime, Integer endTime);

    /**
     * 将多个项目打包成一个总项目
     *
     * @param packDTO 包含包名和子项目ID列表
     * @return 结果
     */
    int pack(PackDTO packDTO);

    /**
     * 根据父项目ID获取其下的所有子项目
     *
     * @param parentId 父项目ID
     * @return 子项目列表
     */
    List<HqProjects> getPackList(Long parentId);
}
