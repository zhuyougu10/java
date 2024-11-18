   package lzpu.logistics.hq.controller;

   import io.swagger.annotations.Api;
   import io.swagger.annotations.ApiOperation;
   import io.swagger.annotations.ApiParam;
   import java.util.List;
   import javax.servlet.http.HttpServletResponse;
   import org.springframework.security.access.prepost.PreAuthorize;
   import org.springframework.beans.factory.annotation.Autowired;
   import org.springframework.web.bind.annotation.*;
   import lzpu.logistics.common.annotation.Log;
   import lzpu.logistics.common.core.controller.BaseController;
   import lzpu.logistics.common.core.domain.AjaxResult;
   import lzpu.logistics.common.enums.BusinessType;
   import lzpu.logistics.hq.domain.HqUnits;
   import lzpu.logistics.hq.service.IHqUnitsService;
   import lzpu.logistics.common.utils.poi.ExcelUtil;
   import lzpu.logistics.common.core.page.TableDataInfo;

   /**
    * 单位Controller
    *
    * @author lgt
    * @date 2024-11-17
    */
   @RestController
   @RequestMapping("/hq/units")
   @Api(tags = "单位管理")
   public class HqUnitsController extends BaseController {

       @Autowired
       private IHqUnitsService hqUnitsService;

       /**
        * 查询单位列表
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:list')")
       @ApiOperation(value = "查询单位列表")
       @GetMapping("/list")
       public TableDataInfo list(@ApiParam(value = "单位查询条件") HqUnits hqUnits) {
           startPage();
           List<HqUnits> list = hqUnitsService.selectHqUnitsList(hqUnits);
           return getDataTable(list);
       }

       /**
        * 导出单位列表
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:export')")
       @Log(title = "单位", businessType = BusinessType.EXPORT)
       @ApiOperation(value = "导出单位列表")
       @PostMapping("/export")
       public void export(HttpServletResponse response, @ApiParam(value = "单位查询条件") HqUnits hqUnits) {
           List<HqUnits> list = hqUnitsService.selectHqUnitsList(hqUnits);
           ExcelUtil<HqUnits> util = new ExcelUtil<>(HqUnits.class);
           util.exportExcel(response, list, "单位数据");
       }

       /**
        * 获取单位详细信息
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:query')")
       @ApiOperation(value = "获取单位详细信息")
       @GetMapping(value = "/{id}")
       public AjaxResult getInfo(@ApiParam(value = "单位ID", required = true) @PathVariable("id") Long id) {
           return success(hqUnitsService.selectHqUnitsById(id));
       }

       /**
        * 新增单位
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:add')")
       @Log(title = "单位", businessType = BusinessType.INSERT)
       @ApiOperation(value = "新增单位")
       @PostMapping
       public AjaxResult add(@ApiParam(value = "单位信息", required = true) @RequestBody HqUnits hqUnits) {
           return toAjax(hqUnitsService.insertHqUnits(hqUnits));
       }

       /**
        * 修改单位
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:edit')")
       @Log(title = "单位", businessType = BusinessType.UPDATE)
       @ApiOperation(value = "修改单位")
       @PutMapping
       public AjaxResult edit(@ApiParam(value = "单位信息", required = true) @RequestBody HqUnits hqUnits) {
           return toAjax(hqUnitsService.updateHqUnits(hqUnits));
       }

       /**
        * 删除单位
        */
       // @PreAuthorize("@ss.hasPermi('hq:units:remove')")
       @Log(title = "单位", businessType = BusinessType.DELETE)
       @ApiOperation(value = "删除单位")
       @DeleteMapping("/{ids}")
       public AjaxResult remove(@ApiParam(value = "单位ID数组", required = true) @PathVariable Long[] ids) {
           return toAjax(hqUnitsService.deleteHqUnitsByIds(ids));
       }
   }
