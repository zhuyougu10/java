package lzpu.logistics.hq.controller.project;

import lzpu.logistics.hq.domain.dto.AddFIleDTO;
import lzpu.logistics.hq.domain.dto.AuditingCheckDTO;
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
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqCheck;
import lzpu.logistics.hq.service.IHqCheckService;

/**
 * 验收Controller
 *
 * @author lgt
 * @date 2024-12-09
 */
@Api(tags = "验收管理")
@RestController
@RequestMapping("/hq/check")
public class HqCheckController extends BaseController {
    @Autowired
    private IHqCheckService hqCheckService;

///**
// * 查询验收列表
// */
//@ApiOperation(value = "查询验收列表", notes = "查询验收列表数据")
//@GetMapping("/list")
//    public TableDataInfo<HqCheck> list(HqCheck hqCheck) {
//        startPage();
//        List<HqCheck> list = hqCheckService.selectHqCheckList(hqCheck);
//        return getDataTable(list);
//    }

//    /**
//     * 导出验收列表
//     */
//    @ApiOperation(value = "导出验收列表", notes = "导出验收列表数据")
//    @Log(title = "验收", businessType = BusinessType.EXPORT)
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, HqCheck hqCheck) {
//        List<HqCheck> list = hqCheckService.selectHqCheckList(hqCheck);
//        ExcelUtil<HqCheck> util = new ExcelUtil<HqCheck>(HqCheck.class);
//        util.exportExcel(response, list, "验收数据");
//    }

    /**
     * 获取验收详细信息
     */
    @ApiOperation(value = "获取验收详细信息", notes = "根据项目编号查询验收详细信息")
    @GetMapping(value = "/{pjtNumber}")
    public R<HqCheck> getInfo(@PathVariable("pjtNumber") String pjtNumber) {
        return R.ok(hqCheckService.selectHqCheckByPjtNumber(pjtNumber));
    }

    /**
     * 新增验收
     */
    @ApiOperation(value = "新增验收", notes = "施工方新增验收信息")
    @Log(title = "验收", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@RequestBody AddFIleDTO dto) {
        return R.toAjax(hqCheckService.insertHqCheck(dto));
    }

    /**
     * 修改验收
     */
    @ApiOperation(value = "学校方审核", notes = "学校方审核项目验收信息")
    @Log(title = "验收", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@RequestBody AuditingCheckDTO dto) {
        return R.toAjax(hqCheckService.updateHqCheck(dto));
    }

    /**
     * 删除验收
     */
    @ApiOperation(value = "删除验收", notes = "根据主键删除验收信息")
    @Log(title = "验收", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R remove(@PathVariable Long[] ids) {
        return R.toAjax(hqCheckService.deleteHqCheckByIds(ids));
    }
}
