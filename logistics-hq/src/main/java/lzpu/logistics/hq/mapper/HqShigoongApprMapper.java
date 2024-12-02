package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lzpu.logistics.hq.domain.HqShigoongAppr;

/**
 * 施工审批流程信息Mapper接口
 *
 * @author lgt
 * @date 2024-11-28
 */
public interface HqShigoongApprMapper extends BaseMapper<HqShigoongAppr> {
    /**
     * 查询施工审批流程信息
     *
     * @param id 施工审批流程信息主键
     * @return 施工审批流程信息
     */
    public HqShigoongAppr selectHqShigoongApprById(Long id);

    /**
     * 查询施工审批流程信息列表
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 施工审批流程信息集合
     */

    public List<HqShigoongAppr> selectHqShigoongApprList(HqShigoongAppr hqShigoongAppr);


    /**
     * 新增施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    public int insertHqShigoongAppr(HqShigoongAppr hqShigoongAppr);

    /**
     * 修改施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    public int updateHqShigoongAppr(HqShigoongAppr hqShigoongAppr);

    /**
     * 删除施工审批流程信息
     *
     * @param id 施工审批流程信息主键
     * @return 结果
     */
    public int deleteHqShigoongApprById(Long id);

    /**
     * 批量删除施工审批流程信息
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqShigoongApprByIds(Long[] ids);
}
