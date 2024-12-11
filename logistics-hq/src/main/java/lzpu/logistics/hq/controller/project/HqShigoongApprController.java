package lzpu.logistics.hq.controller.project;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import lzpu.logistics.common.utils.bean.BeanUtils;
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

//    /**
//     * 导出施工审批流程信息列表
//     */
//    @ApiOperation(value = "导出施工审批流程信息列表", notes = "导出施工审批流程信息列表数据")
////    @PreAuthorize("@ss.hasPermi('hq:appr:export')")
//    @Log(title = "施工审批流程信息", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, HqShigoongAppr hqShigoongAppr) {
//        List<HqShigoongAppr> list = hqShigoongApprService.selectHqShigoongApprList(hqShigoongAppr);
//        ExcelUtil<HqShigoongAppr> util = new ExcelUtil<HqShigoongAppr>(HqShigoongAppr.class);
//        util.exportExcel(response, list, "施工审批流程信息数据");
//    }

//    /**
//     * 获取施工审批流程信息详细信息
//     */
//    @ApiOperation(value = "获取施工审批流程信息详细信息", notes = "根据主键查询施工审批流程信息详细信息")
////    @PreAuthorize("@ss.hasPermi('hq:appr:query')")
//    @GetMapping(value = "/{id}")
//    public R<HqShigoongAppr> getInfo(@ApiParam(value = "施工审批流程信息主键", required = true)
//                                     @PathVariable("id") Long id) {
//        return R.ok(hqShigoongApprService.selectHqShigoongApprById(id));
//    }

    /**
     * 新增施工审批流程信息
     */
    @ApiOperation(value = "添加工作记录", notes = "新增工作记录")
    @PreAuthorize("@ss.hasAnyRoles('school,supervision')")
    @Log(title = "施工审批流程信息", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@ApiParam(value = "施工审批流程信息对象", required = true)
                 @RequestBody AddShigoongApprDTO dto) {
        //todo 推送施工单位和监理单位
        return R.toAjax(hqShigoongApprService.insertHqShigoongAppr(dto));
    }

    @PostMapping("/toBeFinished")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    @ApiOperation(value = "标记项目为完工", notes = "根据项目编号将项目状态标记为完工，进入验收状态")
    public R toBeFinished(String pjtNumber) {
        return R.toAjax(hqShigoongApprService.toBeFinished(pjtNumber));
    }


//    /**
//     * 修改施工审批流程信息
//     */
//    @ApiOperation(value = "修改施工审批流程信息", notes = "修改施工审批流程信息信息")
////    @PreAuthorize("@ss.hasPermi('hq:appr:edit')")
//    @Log(title = "施工审批流程信息", businessType = BusinessType.UPDATE)
//    @PutMapping
//    public R edit(@ApiParam(value = "施工审批流程信息对象", required = true)
//                  @RequestBody HqShigoongAppr hqShigoongAppr) {
//        return R.toAjax(hqShigoongApprService.updateHqShigoongAppr(hqShigoongAppr));
//    }
//
//    /**
//     * 删除施工审批流程信息
//     */
//    @ApiOperation(value = "删除施工审批流程信息", notes = "根据主键删除施工审批流程信息信息")
////    @PreAuthorize("@ss.hasPermi('hq:appr:remove')")
//    @Log(title = "施工审批流程信息", businessType = BusinessType.DELETE)
//    @DeleteMapping("/{ids}")
//    public R remove(@ApiParam(value = "施工审批流程信息主键数组", required = true)
//                    @PathVariable Long[] ids) {
//        return R.toAjax(hqShigoongApprService.deleteHqShigoongApprByIds(ids));
//    }
}
