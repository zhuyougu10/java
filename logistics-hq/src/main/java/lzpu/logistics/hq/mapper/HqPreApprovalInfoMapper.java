package lzpu.logistics.hq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

import lzpu.logistics.hq.domain.HqPreApprovalInfo;

/**
 * 事前审批信息Mapper接口
 *
 * @author lgt
 * @date 2024-11-26
 */
public interface HqPreApprovalInfoMapper extends BaseMapper<HqPreApprovalInfo> {
    /**
     * 查询事前审批信息
     *
     * @param preApprId 事前审批信息主键
     * @return 事前审批信息
     */
    public HqPreApprovalInfo selectHqPreApprovalInfoByPreApprId(Long preApprId);

    /**
     * 查询事前审批信息列表
     *
     * @param hqPreApprovalInfo 事前审批信息
     * @return 事前审批信息集合
     */
    public List<HqPreApprovalInfo> selectHqPreApprovalInfoList(HqPreApprovalInfo hqPreApprovalInfo);

    /**
     * 新增事前审批信息
     *
     * @param hqPreApprovalInfo 事前审批信息
     * @return 结果
     */
    public int insertHqPreApprovalInfo(HqPreApprovalInfo hqPreApprovalInfo);

    /**
     * 修改事前审批信息
     *
     * @param hqPreApprovalInfo 事前审批信息
     * @return 结果
     */
    public int updateHqPreApprovalInfo(HqPreApprovalInfo hqPreApprovalInfo);

    /**
     * 删除事前审批信息
     *
     * @param preApprId 事前审批信息主键
     * @return 结果
     */
    public int deleteHqPreApprovalInfoByPreApprId(Long preApprId);

    /**
     * 批量删除事前审批信息
     *
     * @param preApprIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqPreApprovalInfoByPreApprIds(Long[] preApprIds);

    HqPreApprovalInfo selectOneByPjtNumber(@Param("pjtNumber") String pjtNumber);
}
