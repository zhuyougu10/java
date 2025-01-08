package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.HqShigoongAppr;
import com.baomidou.mybatisplus.extension.service.IService;
import lzpu.logistics.hq.domain.dto.AddShigoongApprDTO;

/**
 * 施工审批流程信息Service接口
 *
 * @author lgt
 * @date 2024-11-28
 */
public interface IHqShigoongApprService extends IService<HqShigoongAppr> {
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
     * @param dto 施工审批流程信息
     * @return 结果
     */
    public HqShigoongAppr insertHqShigoongAppr(AddShigoongApprDTO dto);

    /**
     * 修改施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    public int updateHqShigoongAppr(HqShigoongAppr hqShigoongAppr);

    /**
     * 批量删除施工审批流程信息
     *
     * @param ids 需要删除的施工审批流程信息主键集合
     * @return 结果
     */
    public int deleteHqShigoongApprByIds(Long[] ids);

    /**
     * 删除施工审批流程信息信息
     *
     * @param id 施工审批流程信息主键
     * @return 结果
     */
    public int deleteHqShigoongApprById(Long id);

    HqProjects toBeFinished(String pjtNumber);
}
