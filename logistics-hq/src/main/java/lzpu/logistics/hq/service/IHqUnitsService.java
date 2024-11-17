package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqUnits;

/**
 * 单位Service接口
 * 
 * @author lgt
 * @date 2024-11-17
 */
public interface IHqUnitsService 
{
    /**
     * 查询单位
     * 
     * @param id 单位主键
     * @return 单位
     */
    public HqUnits selectHqUnitsById(Long id);

    /**
     * 查询单位列表
     * 
     * @param hqUnits 单位
     * @return 单位集合
     */
    public List<HqUnits> selectHqUnitsList(HqUnits hqUnits);

    /**
     * 新增单位
     * 
     * @param hqUnits 单位
     * @return 结果
     */
    public int insertHqUnits(HqUnits hqUnits);

    /**
     * 修改单位
     * 
     * @param hqUnits 单位
     * @return 结果
     */
    public int updateHqUnits(HqUnits hqUnits);

    /**
     * 批量删除单位
     * 
     * @param ids 需要删除的单位主键集合
     * @return 结果
     */
    public int deleteHqUnitsByIds(Long[] ids);

    /**
     * 删除单位信息
     * 
     * @param id 单位主键
     * @return 结果
     */
    public int deleteHqUnitsById(Long id);
}
