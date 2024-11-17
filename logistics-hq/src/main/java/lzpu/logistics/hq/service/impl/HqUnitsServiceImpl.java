package lzpu.logistics.hq.service.impl;

import java.util.List;
import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqUnitsMapper;
import lzpu.logistics.hq.domain.HqUnits;
import lzpu.logistics.hq.service.IHqUnitsService;

/**
 * 单位Service业务层处理
 * 
 * @author lgt
 * @date 2024-11-17
 */
@Service
public class HqUnitsServiceImpl implements IHqUnitsService 
{
    @Autowired
    private HqUnitsMapper hqUnitsMapper;

    /**
     * 查询单位
     * 
     * @param id 单位主键
     * @return 单位
     */
    @Override
    public HqUnits selectHqUnitsById(Long id)
    {
        return hqUnitsMapper.selectHqUnitsById(id);
    }

    /**
     * 查询单位列表
     * 
     * @param hqUnits 单位
     * @return 单位
     */
    @Override
    public List<HqUnits> selectHqUnitsList(HqUnits hqUnits)
    {
        return hqUnitsMapper.selectHqUnitsList(hqUnits);
    }

    /**
     * 新增单位
     * 
     * @param hqUnits 单位
     * @return 结果
     */
    @Override
    public int insertHqUnits(HqUnits hqUnits)
    {
        hqUnits.setCreateTime(DateUtils.getNowDate());
        return hqUnitsMapper.insertHqUnits(hqUnits);
    }

    /**
     * 修改单位
     * 
     * @param hqUnits 单位
     * @return 结果
     */
    @Override
    public int updateHqUnits(HqUnits hqUnits)
    {
        hqUnits.setUpdateTime(DateUtils.getNowDate());
        return hqUnitsMapper.updateHqUnits(hqUnits);
    }

    /**
     * 批量删除单位
     * 
     * @param ids 需要删除的单位主键
     * @return 结果
     */
    @Override
    public int deleteHqUnitsByIds(Long[] ids)
    {
        return hqUnitsMapper.deleteHqUnitsByIds(ids);
    }

    /**
     * 删除单位信息
     * 
     * @param id 单位主键
     * @return 结果
     */
    @Override
    public int deleteHqUnitsById(Long id)
    {
        return hqUnitsMapper.deleteHqUnitsById(id);
    }
}
