package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.HqProjectChange;
import lzpu.logistics.hq.domain.dto.AuditDto;
import lzpu.logistics.hq.domain.dto.HqProjectChangeDto;

import java.util.List;

/**
 * 项目变更Service接口
 *
 * @author gpt
 * @date 2024-07-26
 */
public interface IHqProjectChangeService {
    /**
     * 新增项目变更
     *
     * @param projectChangeDto 项目变更
     * @return 结果
     */
    HqProjectChange insertHqProjectChange(HqProjectChangeDto projectChangeDto);

    /**
     * 查询项目变更列表
     *
     * @param projectId 项目ID
     * @return 项目变更集合
     */
    List<HqProjectChange> selectHqProjectChangeListByProjectId(Long projectId);

    /**
     * 审核项目变更
     *
     * @param changeId 变更ID
     * @param auditDto 审核DTO
     * @return 结果
     */
    int auditProjectChange(Long changeId, AuditDto auditDto);
} 