package lzpu.logistics.hq.controller;

import java.util.ArrayList;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.vo.IndexListVo;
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
 * @date 2024-11-18
 */
@RestController
@Api(tags = "项目信息管理")
@RequestMapping("/hq/projects")
public class HqProjectsController extends BaseController
{
    @Autowired
    private IHqProjectsService hqProjectsService;

    /**
     * 查询项目信息列表
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:list')")
    @GetMapping("/list")
    public TableDataInfo list(HqProjects hqProjects)
    {
        startPage();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        return getDataTable(list);
    }

    /**
     * 导出项目信息列表
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:export')")
    @Log(title = "项目信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, HqProjects hqProjects)
    {
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        ExcelUtil<HqProjects> util = new ExcelUtil<HqProjects>(HqProjects.class);
        util.exportExcel(response, list, "项目信息数据");
    }

    /**
     * 获取项目信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(hqProjectsService.selectHqProjectsById(id));
    }

    /**
     * 新增项目信息
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:add')")
    @Log(title = "项目信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody HqProjects hqProjects)
    {
        return toAjax(hqProjectsService.insertHqProjects(hqProjects));
    }

    /**
     * 修改项目信息
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:edit')")
    @Log(title = "项目信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody HqProjects hqProjects)
    {
        return toAjax(hqProjectsService.updateHqProjects(hqProjects));
    }

    /**
     * 删除项目信息
     */
    @PreAuthorize("@ss.hasPermi('hq:projects:remove')")
    @Log(title = "项目信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(hqProjectsService.deleteHqProjectsByIds(ids));
    }

    /**
     * 首页显示列表
     */
    @GetMapping("/IndexList")
    @ApiOperation(value = "首页显示项目列表")
    public TableDataInfo IndexList() {

        HqProjects hqProjects = new HqProjects();
        hqProjects.setIsPkgPjt(0);
         startPage();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        List<IndexListVo> listVos = BeanUtils.copyList(list, IndexListVo.class);
        return getDataTable(listVos);
    }

}
