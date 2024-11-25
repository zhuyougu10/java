package lzpu.logistics.hq.mapper;

import lzpu.logistics.hq.domain.HqUnits;
import lzpu.logistics.hq.domain.vo.UserVO;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;

import java.util.List;

import lzpu.logistics.hq.domain.HqUserUnit;

/**
 * 用户单位关联Mapper接口
 *
 * @author lgt
 * @date 2024-11-19
 */
public interface HqUserUnitMapper {
    /**
     * 查询用户单位关联
     *
     * @param id 用户单位关联主键
     * @return 用户单位关联
     */
    HqUserUnit selectHqUserUnitById(Long id);

    List<HqUnits> selectUserUnitList(@Param("userId") Long userId);

    /**
     * 查询用户单位关联列表
     *
     * @param hqUserUnit 用户单位关联
     * @return 用户单位关联集合
     */
    List<HqUserUnit> selectHqUserUnitList(HqUserUnit hqUserUnit);

    /**
     * 新增用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    int insertHqUserUnit(HqUserUnit hqUserUnit);


    int insertBatch(@Param("hqUserUnitCollection") Collection<HqUserUnit> hqUserUnitCollection);

    /**
     * 修改用户单位关联
     *
     * @param hqUserUnit 用户单位关联
     * @return 结果
     */
    public int updateHqUserUnit(HqUserUnit hqUserUnit);

    /**
     * 删除用户单位关联
     *
     * @param id 用户单位关联主键
     * @return 结果
     */
    public int deleteHqUserUnitById(Long id);

    /**
     * 批量删除用户单位关联
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    int deleteHqUserUnitByIds(Long[] ids);

    int deleteByUserIds(@Param("userIds") Long[] userIds);

    int deleteByUserId(@Param("userId") Long userId);


}
