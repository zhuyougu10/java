package lzpu.logistics.hq.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.dto.BudgetDTO;
import lzpu.logistics.hq.domain.dto.HqProjectsQueryDTO;
import lzpu.logistics.hq.domain.vo.IndexListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.service.IHqProjectsService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 项目信息Controller
 *
 * @author lgt
 * @date 2024-11-20
 */
@Api(tags = "项目信息管理")
@RestController
@RequestMapping("/hq/projects")
public class HqProjectsController extends BaseController
{
    @Autowired
    private IHqProjectsService hqProjectsService;

    /**
     * 查询项目信息列表
     */
    @ApiOperation(value = "查询项目信息列表")
    @GetMapping("/list")
    public TableDataInfo list(@ApiParam(value = "项目信息查询条件")HqProjectsQueryDTO hqProjectsQueryDTO)
    {
        HqProjects hqProjects = new HqProjects();
        BeanUtils.copyBeanProp(hqProjects,hqProjectsQueryDTO);
        startPage();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        return getDataTable(list);
    }

    /**
     * 导出项目信息列表
     */
    @ApiOperation(value = "导出项目信息列表")
    @Log(title = "项目信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, @ApiParam(value = "项目信息查询条件") HqProjects hqProjects)
    {
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        ExcelUtil<HqProjects> util = new ExcelUtil<HqProjects>(HqProjects.class);
        util.exportExcel(response, list, "项目信息数据");
    }

    /**
     * 获取项目信息详细信息
     */
    @ApiOperation(value = "获取项目信息详细信息")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@ApiParam(value = "项目ID", required = true) @PathVariable("id") Long id)
    {
        return success(hqProjectsService.selectHqProjectsById(id));
    }

    /**
     * 新增项目信息
     */
    @ApiOperation(value = "新增项目信息")
    @Log(title = "项目信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@ApiParam(value = "项目信息DTO") @RequestBody BudgetDTO budgetDto)
    {
        HqProjects hqProjects = new HqProjects();
        BeanUtils.copyBeanProp(hqProjects, budgetDto);

        return toAjax(hqProjectsService.insertHqProjects(hqProjects));
    }

    /**
     * 修改项目信息
     */
    @ApiOperation(value = "修改项目信息")
    @Log(title = "项目信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@ApiParam(value = "项目信息") @RequestBody HqProjects hqProjects)
    {
        return toAjax(hqProjectsService.updateHqProjects(hqProjects));
    }

    /**
     * 删除项目信息
     */
    @ApiOperation(value = "删除项目信息")
    @Log(title = "项目信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@ApiParam(value = "项目ID数组", required = true) @PathVariable Long[] ids)
    {
        return toAjax(hqProjectsService.deleteHqProjectsByIds(ids));
    }

    /**
     * 首页显示列表
     */
    @ApiOperation(value = "首页显示项目列表")
    @GetMapping("/IndexList")
    public TableDataInfo IndexList()
    {
        HqProjects hqProjects = new HqProjects();
        hqProjects.setIsPkgPjt(0);
        startPage();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        List<IndexListVO> listVos = BeanUtils.copyList(list, IndexListVO.class);
        return getDataTable(listVos);
    }
}
