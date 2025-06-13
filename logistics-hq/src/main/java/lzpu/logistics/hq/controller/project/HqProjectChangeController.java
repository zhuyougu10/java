package lzpu.logistics.hq.controller.project;

import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqProjectChange;
import lzpu.logistics.hq.domain.dto.AuditDto;
import lzpu.logistics.hq.domain.dto.HqProjectChangeDto;
import lzpu.logistics.hq.service.IHqProjectChangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目变更Controller
 *
 * @author gpt
 * @date 2024-07-26
 */
@RestController
@RequestMapping("/project/change")
public class HqProjectChangeController extends BaseController {

    @Autowired
    private IHqProjectChangeService projectChangeService;

    /**
     * 新增项目变更申请
     */
//    @PreAuthorize("@ss.hasPermi('hq:change:add')")
    @Log(title = "项目变更申请", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody HqProjectChangeDto projectChangeDto) {
        return AjaxResult.success(projectChangeService.insertHqProjectChange(projectChangeDto));
    }

    /**
     * 查询项目变更列表
     */
//    @PreAuthorize("@ss.hasPermi('hq:change:list')")
    @GetMapping("/list/{projectId}")
    public AjaxResult list(@PathVariable("projectId") Long projectId) {
        List<HqProjectChange> list = projectChangeService.selectHqProjectChangeListByProjectId(projectId);
        return AjaxResult.success(list);
    }

    /**
     * 审核项目变更申请
     */
//    @PreAuthorize("@ss.hasPermi('hq:change:audit')")
    @Log(title = "项目变更审核", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/{changeId}")
    public AjaxResult audit(@PathVariable("changeId") Long changeId, @RequestBody AuditDto auditDto) {
        return toAjax(projectChangeService.auditProjectChange(changeId, auditDto));
    }
}
