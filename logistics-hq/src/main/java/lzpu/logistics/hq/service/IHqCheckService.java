package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqCheck;
import com.baomidou.mybatisplus.extension.service.IService;
import lzpu.logistics.hq.domain.dto.AcceptanceNoticeDTO;
import lzpu.logistics.hq.domain.dto.AddFileDTO;
import lzpu.logistics.hq.domain.dto.AuditingCheckDTO;
import lzpu.logistics.hq.domain.dto.SupervisorAuditingDTO;

/**
 * 验收Service接口
 *
 * @author lgt
 * @date 2024-12-09
 */
public interface IHqCheckService extends IService<HqCheck> {
    /**
     * 查询验收
     *
     * @param pjtNumber 验收主键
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
     * @param dto 验收
     * @return 结果
     */
    public HqCheck insertHqCheck(AddFileDTO dto);

    /**
     * 修改验收
     *
     * @param dto 验收
     * @return 结果
     */
    public HqCheck updateHqCheck(AuditingCheckDTO dto);

    /**
     * 批量删除验收
     *
     * @param ids 需要删除的验收主键集合
     * @return 结果
     */
    public int deleteHqCheckByIds(Long[] ids);

    /**
     * 删除验收信息
     *
     * @param id 验收主键
     * @return 结果
     */
    public int deleteHqCheckById(Long id);

    HqCheck supervisorAuditing(SupervisorAuditingDTO dto);

    HqCheck acceptanceNotice(AcceptanceNoticeDTO dto);

    HqCheck completeRectification(String pjtNumber);
}
