package lzpu.logistics.hq.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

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
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqFile;
import lzpu.logistics.hq.service.IHqFileService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 常用文件Controller
 *
 * @author lgt
 * @date 2025-03-04
 */
@Api(tags = "常用文件管理")
@RestController
@RequestMapping("/hq/file")
public class HqFileController extends BaseController {
    @Autowired
    private IHqFileService hqFileService;

    /**
     * 查询常用文件列表
     */
    @ApiOperation(value = "查询常用文件列表", notes = "查询常用文件列表数据")
    @GetMapping("/list")
    public TableDataInfo<HqFile> list(HqFile hqFile) {
        startPage();
        List<HqFile> list = hqFileService.selectHqFileList(hqFile);
        return getDataTable(list);
    }

    /**
     * 导出常用文件列表
     */
    @ApiOperation(value = "导出常用文件列表", notes = "导出常用文件列表数据")
    @Log(title = "常用文件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, HqFile hqFile) {
        List<HqFile> list = hqFileService.selectHqFileList(hqFile);
        ExcelUtil<HqFile> util = new ExcelUtil<HqFile>(HqFile.class);
        util.exportExcel(response, list, "常用文件数据");
    }

    /**
     * 获取常用文件详细信息
     */
    @ApiOperation(value = "获取常用文件详细信息", notes = "根据主键查询常用文件详细信息")
    @GetMapping(value = "/{id}")
    public R<HqFile> getInfo(@PathVariable("id") Long id) {
        return R.ok(hqFileService.selectHqFileById(id));
    }

    /**
     * 新增常用文件
     */
    @ApiOperation(value = "新增常用文件", notes = "新增常用文件信息")
    @PreAuthorize("@ss.hasPermi('hq:file:add')")
    @Log(title = "常用文件", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@RequestBody HqFile hqFile) {
        return R.toAjax(hqFileService.insertHqFile(hqFile));
    }

    /**
     * 修改常用文件
     */
    @ApiOperation(value = "修改常用文件", notes = "修改常用文件信息")
    @PreAuthorize("@ss.hasPermi('hq:file:edit')")
    @Log(title = "常用文件", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@RequestBody HqFile hqFile) {
        return R.toAjax(hqFileService.updateHqFile(hqFile));
    }

    /**
     * 删除常用文件
     */
    @ApiOperation(value = "删除常用文件", notes = "根据主键删除常用文件信息")
    @PreAuthorize("@ss.hasPermi('hq:file:remove')")
    @Log(title = "常用文件", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public R remove(@PathVariable Long[] ids) {
        return R.toAjax(hqFileService.deleteHqFileByIds(ids));
    }
}
