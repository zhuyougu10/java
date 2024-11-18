package lzpu.logistics.hq.service.impl;

import java.util.List;
import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.service.IHqProjectsService;

/**
 * 项目信息Service业务层处理
 * 
 * @author lgt
 * @date 2024-11-18
 */
@Service
public class HqProjectsServiceImpl implements IHqProjectsService 
{
    @Autowired
    private HqProjectsMapper hqProjectsMapper;

    /**
     * 查询项目信息
     * 
     * @param id 项目信息主键
     * @return 项目信息
     */
    @Override
    public HqProjects selectHqProjectsById(Long id)
    {
        return hqProjectsMapper.selectHqProjectsById(id);
    }

    /**
     * 查询项目信息列表
     * 
     * @param hqProjects 项目信息
     * @return 项目信息
     */
    @Override
    public List<HqProjects> selectHqProjectsList(HqProjects hqProjects)
    {
        return hqProjectsMapper.selectHqProjectsList(hqProjects);
    }

    /**
     * 新增项目信息
     * 
     * @param hqProjects 项目信息
     * @return 结果
     */
    @Override
    public int insertHqProjects(HqProjects hqProjects)
    {
        hqProjects.setCreateTime(DateUtils.getNowDate());
        return hqProjectsMapper.insertHqProjects(hqProjects);
    }

    /**
     * 修改项目信息
     * 
     * @param hqProjects 项目信息
     * @return 结果
     */
    @Override
    public int updateHqProjects(HqProjects hqProjects)
    {
        hqProjects.setUpdateTime(DateUtils.getNowDate());
        return hqProjectsMapper.updateHqProjects(hqProjects);
    }

    /**
     * 批量删除项目信息
     * 
     * @param ids 需要删除的项目信息主键
     * @return 结果
     */
    @Override
    public int deleteHqProjectsByIds(Long[] ids)
    {
        return hqProjectsMapper.deleteHqProjectsByIds(ids);
    }

    /**
     * 删除项目信息信息
     * 
     * @param id 项目信息主键
     * @return 结果
     */
    @Override
    public int deleteHqProjectsById(Long id)
    {
        return hqProjectsMapper.deleteHqProjectsById(id);
    }
}
