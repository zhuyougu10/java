package lzpu.logistics.hq.controller.project;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AddShigoongApprDTO;
import lzpu.logistics.hq.domain.vo.ShigoongApprListVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqShigoongAppr;
import lzpu.logistics.hq.service.IHqShigoongApprService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 施工流程信息Controller
 *
 * @author lgt
 * @date 2024-11-28
 */
@Api(tags = "施工流程信息管理")
@RestController
@RequestMapping("/hq/appr")
public class HqShigoongApprController extends BaseController {
    @Autowired
    private IHqShigoongApprService hqShigoongApprService;

    /**
     * 查询施工审批流程信息列表
     */
    @ApiOperation(value = "根据项目编号查询施工审批流程信息列表", notes = "查询施工审批流程信息列表数据")
//    @PreAuthorize("@ss.hasPermi('hq:appr:list')")
    @GetMapping("/list")
    public TableDataInfo<ShigoongApprListVO> list(String pjtNumber) {
        startPage();
        List<HqShigoongAppr> list = hqShigoongApprService.selectHqShigoongApprList(new HqShigoongAppr() {{
            setPjtNumber(pjtNumber);
        }});
        return getDataTable(BeanUtils.copyList(list, ShigoongApprListVO.class));
    }

    /**
     * 新增施工审批流程信息
     */
    @ApiOperation(value = "添加工作记录", notes = "新增工作记录")
    @PreAuthorize("@ss.hasAnyRoles('school,supervision')")
    @Log(title = "施工审批流程信息", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@ApiParam(value = "施工审批流程信息对象", required = true)
                 @RequestBody AddShigoongApprDTO dto) {
        return R.toAjax(hqShigoongApprService.insertHqShigoongAppr(dto));
    }

    /**
     * 施工方反馈整改
     */
    @ApiOperation(value = "施工方反馈整改")
    @PreAuthorize("@ss.hasAnyRoles('construction')")
    @Log(title = "施工审批流程信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@RequestBody HqShigoongAppr apprFromRequest) {
        // 1. 根据ID从数据库获取完整的实体
        HqShigoongAppr fullAppr = hqShigoongApprService.getById(apprFromRequest.getId());
        if (fullAppr == null) {
            return R.fail("操作失败，工作记录不存在");
        }

        // 2. 更新反馈内容
        fullAppr.setFeedback(apprFromRequest.getFeedback());

        // 3. 使用完整的实体信息来完成待办
        // HqProjects project = todoAspect.getProjectByNumber(fullAppr.getPjtNumber());
        // if (project != null) {
        //     todoAspect.completeTodo(getUserId(), project.getId(), "42" + fullAppr.getId());
        //     todoAspect.pushToDoReminders(project.getPrincipalId(), project.getName(), "整改反馈：" + fullAppr.getFeedback());
        //     todoAspect.pushToDoReminders(project.getSupervisorUserId(), project.getName(), "整改反馈：" + fullAppr.getFeedback());
        // }

        // 4. 更新数据库
        return R.toAjax(hqShigoongApprService.updateById(fullAppr));
    }


    @PostMapping("/toBeFinished")
    @PreAuthorize("@ss.hasAnyRoles('construction')")
    @ApiOperation(value = "标记项目为完工", notes = "根据项目编号将项目状态标记为完工，进入验收状态")
    public R toBeFinished(@RequestBody String pjtNumber) {
        if (pjtNumber == null || pjtNumber.trim().isEmpty()) {
            return R.fail("项目编号不能为空");
        }
        return R.toAjax(hqShigoongApprService.toBeFinished(pjtNumber));
    }
}
