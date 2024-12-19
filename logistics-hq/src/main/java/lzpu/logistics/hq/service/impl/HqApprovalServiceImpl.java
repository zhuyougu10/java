package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
        import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqApprovalMapper;
import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.service.IHqApprovalService;

/**
 * 审批Service业务层处理
 *
 * @author lgt
 * @date 2024-12-19
 */
@Service
public class HqApprovalServiceImpl extends ServiceImpl<HqApprovalMapper, HqApproval> implements IHqApprovalService {
    @Autowired
    private HqApprovalMapper hqApprovalMapper;

    /**
     * 查询审批
     *
     * @param id 审批主键
     * @return 审批
     */
    @Override
    public HqApproval selectHqApprovalById(Long id) {
        return hqApprovalMapper.selectHqApprovalById(id);
    }

    /**
     * 查询审批列表
     *
     * @param hqApproval 审批
     * @return 审批
     */
    @Override
    public List<HqApproval> selectHqApprovalList(HqApproval hqApproval) {
        return hqApprovalMapper.selectHqApprovalList(hqApproval);
    }

    /**
     * 新增审批
     *
     * @param hqApproval 审批
     * @return 结果
     */
    @Override
    public int insertHqApproval(HqApproval hqApproval) {
                hqApproval.setCreateTime(DateUtils.getNowDate());
            return hqApprovalMapper.insertHqApproval(hqApproval);
    }

    /**
     * 修改审批
     *
     * @param hqApproval 审批
     * @return 结果
     */
    @Override
    public int updateHqApproval(HqApproval hqApproval) {
                hqApproval.setUpdateTime(DateUtils.getNowDate());
        return hqApprovalMapper.updateHqApproval(hqApproval);
    }

    /**
     * 批量删除审批
     *
     * @param ids 需要删除的审批主键
     * @return 结果
     */
    @Override
    public int deleteHqApprovalByIds(Long[] ids) {
        return hqApprovalMapper.deleteHqApprovalByIds(ids);
    }

    /**
     * 删除审批信息
     *
     * @param id 审批主键
     * @return 结果
     */
    @Override
    public int deleteHqApprovalById(Long id) {
        return hqApprovalMapper.deleteHqApprovalById(id);
    }
}
