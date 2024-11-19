package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqUserUnit;

/**
 * 用户单位关联Service接口
 *
 * @author lgt
 * @date 2024-11-19
 */
public interface IHqUserUnitService
{
    /**
     * 查询用户单位关联
     *
     * @param id 用户单位关联主键
     * @return 用户单位关联
     */
    public HqUserUnit selectHqUserUnitById(Long id);

    /**
     * 查询用户单位关联列表
     *
     * @param hqUserUnit 用户单位关联
     * @return 用户单位关联集合
     */
    public List<HqUserUnit> selectHqUserUnitList(HqUserUnit hqUserUnit);

    /**
     * 新增用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    public int insertHqUserUnit(HqUserUnit hqUserUnit);

    /**
     * 修改用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    public int updateHqUserUnit(HqUserUnit hqUserUnit);

    /**
     * 批量删除用户单位关联
     *
     * @param ids 需要删除的用户单位关联主键集合
     * @return 结果
     */
    public int deleteHqUserUnitByIds(Long[] ids);

    public int insertBatch(List<HqUserUnit> hqUserUnitCollection);

    /**
     * 删除用户单位关联信息
     *
     * @param id 用户单位关联主键
     * @return 结果
     */
    public int deleteHqUserUnitById(Long id);
}
