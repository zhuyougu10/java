package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqShigoongApprMapper;
import lzpu.logistics.hq.domain.HqShigoongAppr;
import lzpu.logistics.hq.service.IHqShigoongApprService;

/**
 * 施工审批流程信息Service业务层处理
 *
 * @author lgt
 * @date 2024-11-28
 */
@Service
public class HqShigoongApprServiceImpl extends ServiceImpl<HqShigoongApprMapper, HqShigoongAppr> implements IHqShigoongApprService {
    @Autowired
    private HqShigoongApprMapper hqShigoongApprMapper;

    /**
     * 查询施工审批流程信息
     *
     * @param id 施工审批流程信息主键
     * @return 施工审批流程信息
     */
    @Override
    public HqShigoongAppr selectHqShigoongApprById(Long id) {
        return hqShigoongApprMapper.selectHqShigoongApprById(id);
    }

    /**
     * 查询施工审批流程信息列表
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 施工审批流程信息
     */
    @Override
    public List<HqShigoongAppr> selectHqShigoongApprList(HqShigoongAppr hqShigoongAppr) {
        return hqShigoongApprMapper.selectHqShigoongApprList(hqShigoongAppr);
    }

    /**
     * 新增施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    @Override
    public int insertHqShigoongAppr(HqShigoongAppr hqShigoongAppr) {
            return hqShigoongApprMapper.insertHqShigoongAppr(hqShigoongAppr);
    }

    /**
     * 修改施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    @Override
    public int updateHqShigoongAppr(HqShigoongAppr hqShigoongAppr) {
        return hqShigoongApprMapper.updateHqShigoongAppr(hqShigoongAppr);
    }

    /**
     * 批量删除施工审批流程信息
     *
     * @param ids 需要删除的施工审批流程信息主键
     * @return 结果
     */
    @Override
    public int deleteHqShigoongApprByIds(Long[] ids) {
        return hqShigoongApprMapper.deleteHqShigoongApprByIds(ids);
    }

    /**
     * 删除施工审批流程信息信息
     *
     * @param id 施工审批流程信息主键
     * @return 结果
     */
    @Override
    public int deleteHqShigoongApprById(Long id) {
        return hqShigoongApprMapper.deleteHqShigoongApprById(id);
    }
}
