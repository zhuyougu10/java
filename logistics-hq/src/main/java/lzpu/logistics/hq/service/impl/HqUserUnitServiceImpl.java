package lzpu.logistics.hq.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqUserUnitMapper;
import lzpu.logistics.hq.domain.HqUserUnit;
import lzpu.logistics.hq.service.IHqUserUnitService;

/**
 * 用户单位关联Service业务层处理
 *
 * @author lgt
 * @date 2024-11-19
 */
@Service
public class HqUserUnitServiceImpl implements IHqUserUnitService
{
    @Autowired
    private HqUserUnitMapper hqUserUnitMapper;

    /**
     * 查询用户单位关联
     *
     * @param id 用户单位关联主键
     * @return 用户单位关联
     */
    @Override
    public HqUserUnit selectHqUserUnitById(Long id)
    {
        return hqUserUnitMapper.selectHqUserUnitById(id);
    }

    /**
     * 查询用户单位关联列表
     *
     * @param hqUserUnit 用户单位关联
     * @return 用户单位关联
     */
    @Override
    public List<HqUserUnit> selectHqUserUnitList(HqUserUnit hqUserUnit)
    {
        return hqUserUnitMapper.selectHqUserUnitList(hqUserUnit);
    }

    /**
     * 新增用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    @Override
    public int insertHqUserUnit(HqUserUnit hqUserUnit)
    {
        return hqUserUnitMapper.insertHqUserUnit(hqUserUnit);
    }

    /**
     * 修改用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    @Override
    public int updateHqUserUnit(HqUserUnit hqUserUnit)
    {
        return hqUserUnitMapper.updateHqUserUnit(hqUserUnit);
    }

    /**
     * 批量删除用户单位关联
     *
     * @param ids 需要删除的用户单位关联主键
     * @return 结果
     */
    @Override
    public int deleteHqUserUnitByIds(Long[] ids)
    {
        return hqUserUnitMapper.deleteHqUserUnitByIds(ids);
    }

    @Override
    public int insertBatch(List<HqUserUnit> hqUserUnitCollection) {
        return hqUserUnitMapper.insertBatch(hqUserUnitCollection);
    }

    /**
     * 删除用户单位关联信息
     *
     * @param id 用户单位关联主键
     * @return 结果
     */
    @Override
    public int deleteHqUserUnitById(Long id)
    {
        return hqUserUnitMapper.deleteHqUserUnitById(id);
    }
}
