package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqApproval;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 审批Service接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface IHqApprovalService extends IService<HqApproval> {
    /**
     * 查询审批
     *
     * @param id 审批主键
     * @return 审批
     */
    public HqApproval selectHqApprovalById(Long id);

    /**
     * 查询审批列表
     *
     * @param hqApproval 审批
     * @return 审批集合
     */
    public List<HqApproval> selectHqApprovalList(HqApproval hqApproval);

    /**
     * 新增审批
     *
     * @param hqApproval 审批
     * @return 结果
     */
    public int insertHqApproval(HqApproval hqApproval);

    /**
     * 修改审批
     *
     * @param hqApproval 审批
     * @return 结果
     */
    public int updateHqApproval(HqApproval hqApproval);

    /**
     * 批量删除审批
     *
     * @param ids 需要删除的审批主键集合
     * @return 结果
     */
    public int deleteHqApprovalByIds(Long[] ids);

    /**
     * 删除审批信息
     *
     * @param id 审批主键
     * @return 结果
     */
    public int deleteHqApprovalById(Long id);
}
