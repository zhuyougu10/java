package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqCountersign;

/**
 * 合同会签信息Mapper接口
 *
 * @author lgt
 * @date 2024-11-26
 */
public interface HqCountersignMapper extends BaseMapper<HqCountersign> {
    /**
     * 查询合同会签信息
     *
     * @param id 合同会签信息主键
     * @return 合同会签信息
     */
    public HqCountersign selectHqCountersignById(Long id);

    /**
     * 查询合同会签信息列表
     *
     * @param hqCountersign 合同会签信息
     * @return 合同会签信息集合
     */
    public List<HqCountersign> selectHqCountersignList(HqCountersign hqCountersign);

    /**
     * 新增合同会签信息
     *
     * @param hqCountersign 合同会签信息
     * @return 结果
     */
    public int insertHqCountersign(HqCountersign hqCountersign);

    /**
     * 修改合同会签信息
     *
     * @param hqCountersign 合同会签信息
     * @return 结果
     */
    public int updateHqCountersign(HqCountersign hqCountersign);

    /**
     * 删除合同会签信息
     *
     * @param id 合同会签信息主键
     * @return 结果
     */
    public int deleteHqCountersignById(Long id);

    /**
     * 批量删除合同会签信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqCountersignByIds(Long[] ids);
}
