package lzpu.logistics.hq.controller.project;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.domain.dto.HqProjectsQueryDTO;
import lzpu.logistics.hq.domain.dto.PackDTO;
import lzpu.logistics.hq.domain.vo.IndexListVO;
import lzpu.logistics.hq.domain.vo.ReportVO;
import lzpu.logistics.hq.domain.vo.MonitoringStatusVo;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.service.IHqProjectsService;
import lzpu.logistics.hq.service.IHqMonitoringService;
import lzpu.logistics.common.core.page.TableDataInfo;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 项目信息Controller
 *
 * @author lgt
 * @date 2024-11-20
 */
@Api(tags = "项目信息管理")
@RestController
@RequestMapping("/hq/projects")
public class HqProjectsController extends BaseController {
    @Autowired
    private IHqProjectsService hqProjectsService;
    
    @Autowired
    private IHqMonitoringService hqMonitoringService;

    /**
     * 查询项目信息列表
     */
    @ApiOperation(value = "查询项目信息列表")
    @GetMapping("/list")
    public TableDataInfo<HqProjects> list(@ApiParam(value = "项目信息查询条件") HqProjectsQueryDTO hqProjectsQueryDTO) {
        HqProjects hqProjects = new HqProjects();
        BeanUtils.copyBeanProp(hqProjects, hqProjectsQueryDTO);
        hqProjects.setCreateTime(hqProjectsQueryDTO.getCreateTime());
        startPage();
        startOrderBy();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        
        // 为每个项目添加监控状态信息
        for (HqProjects project : list) {
            List<MonitoringStatusVo> monitoringStatusList = hqMonitoringService.getProjectMonitoringStatus(project.getId());
            project.setMonitoringStatus(monitoringStatusList);
        }
        
        return getDataTable(list);
    }

    /**
     * 获取项目信息详细信息
     */
    @ApiOperation(value = "获取项目信息详细信息")
    @GetMapping(value = "/{id}")
    public R<HqProjects> getInfo(@ApiParam(value = "项目ID", required = true) @PathVariable("id") Long id) {
        return R.ok(hqProjectsService.selectHqProjectsById(id));
    }

    /**
     * 新增项目信息
     */
    @ApiOperation(value = "编制预算新增项目")
    @Log(title = "项目信息", businessType = BusinessType.INSERT)
    @PostMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R<HqProjects> add(@ApiParam(value = "项目信息DTO") @RequestBody AddProjectsDTO addProjectsDto) {
        return R.toAjax(hqProjectsService.insertHqProjects(addProjectsDto));
    }

    /**
     * 修改项目信息
     */
    @ApiOperation(value = "修改项目信息")
    @Log(title = "项目信息", businessType = BusinessType.UPDATE)
    @PutMapping
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R edit(@ApiParam(value = "项目信息") @RequestBody AddProjectsDTO addProjectsDto) {
        return R.toAjax(hqProjectsService.updateHqProjects(addProjectsDto));
    }

    /**
     * 删除项目信息
     */
    @ApiOperation(value = "删除项目信息")
    @Log(title = "项目信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R remove(@ApiParam(value = "项目ID数组", required = true) @PathVariable Long[] ids) {
        return R.toAjax(hqProjectsService.deleteHqProjectsByIds(ids));
    }

    /**
     * 首页显示列表
     */
    @ApiOperation(value = "首页显示项目列表")
    @GetMapping("/IndexList")
    public TableDataInfo<IndexListVO> IndexList() {
        HqProjects hqProjects = new HqProjects();
        hqProjects.setIsPkgPjt(0L);
        startPage();
        List<HqProjects> list = hqProjectsService.selectHqProjectsList(hqProjects);
        
        // 为每个项目添加监控状态信息，用于首页进度展示
        for (HqProjects project : list) {
            List<MonitoringStatusVo> monitoringStatusList = hqMonitoringService.getProjectMonitoringStatus(project.getId());
            project.setMonitoringStatus(monitoringStatusList);
        }
        
        List<IndexListVO> listVos = BeanUtils.copyList(list, IndexListVO.class);
        return getDataTable(listVos);
    }

    @ApiOperation(value = "按开始时间查询项目列表")
    @GetMapping("/listByStartTime")
    public TableDataInfo<ReportVO> listByStartTime(Integer startTime) {
        startPage();
        return getDataTable(hqProjectsService.listByStartTime(startTime));
    }

    @ApiOperation(value = "按开始时间导出项目列表")
    @GetMapping("/exportByStartTime")
    public void exportByStartTime(HttpServletResponse response, Integer startTime) {
        List<ReportVO> list = hqProjectsService.listByStartTime(startTime);
        ExcelUtil<ReportVO> util = new ExcelUtil<>(ReportVO.class);
        util.exportExcel(response, list, "项目信息数据");

    }

    @ApiOperation(value = "根据项目编号打包zip文件")
    @GetMapping("/downloadZip")
    public void downloadZip(String pjtNumber, HttpServletResponse response) {
        hqProjectsService.downloadZip(pjtNumber, response);
    }

    @ApiOperation("已完工数量和未完工数量")
    @GetMapping("/getFinishedCount")
    public R<Map<String, Long>> getFinishedCount(@RequestParam(required = false) Integer startTime, @RequestParam(required = false) Integer endTime) {
        return R.ok(hqProjectsService.getFinishedCount(startTime, endTime));
    }

    @ApiOperation(value = "将多个项目打包成一个总项目")
    @PostMapping("/pack")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R pack(@RequestBody PackDTO packDTO) {
        return R.toAjax(hqProjectsService.pack(packDTO));
    }

    /**
     * 获取打包项目的子项目列表
     */
    @GetMapping("/getPackList")
    public TableDataInfo getPackList(@RequestParam("pjtId") Long parentId) {
        List<HqProjects> list = hqProjectsService.getPackList(parentId);
        return getDataTable(list);
    }
}
