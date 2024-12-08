package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqCheck;

/**
 * 验收Mapper接口
 *
 * @author lgt
 * @date 2024-12-09
 */
public interface HqCheckMapper extends BaseMapper<HqCheck> {
    /**
     * 查询验收
     *
     * @param id 验收主键
     * @return 验收
     */
    public HqCheck selectHqCheckByPjtNumber(String pjtNumber);

    /**
     * 查询验收列表
     *
     * @param hqCheck 验收
     * @return 验收集合
     */
    public List<HqCheck> selectHqCheckList(HqCheck hqCheck);

    /**
     * 新增验收
     *
     * @param hqCheck 验收
     * @return 结果
     */
    public int insertHqCheck(HqCheck hqCheck);

    /**
     * 修改验收
     *
     * @param hqCheck 验收
     * @return 结果
     */
    public int updateHqCheck(HqCheck hqCheck);

    /**
     * 删除验收
     *
     * @param id 验收主键
     * @return 结果
     */
    public int deleteHqCheckById(Long id);

    /**
     * 批量删除验收
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqCheckByIds(Long[] ids);
}
