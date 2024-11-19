package lzpu.logistics.hq.controller;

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
import lzpu.logistics.common.annotation.Log;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.common.enums.BusinessType;
import lzpu.logistics.hq.domain.HqUserUnit;
import lzpu.logistics.hq.service.IHqUserUnitService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 用户单位关联Controller
 * 
 * @author lgt
 * @date 2024-11-19
 */
@RestController
@RequestMapping("/hq/user_unit")
public class HqUserUnitController extends BaseController
{
    @Autowired
    private IHqUserUnitService hqUserUnitService;

    /**
     * 查询用户单位关联列表
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:list')")
    @GetMapping("/list")
    public TableDataInfo list(HqUserUnit hqUserUnit)
    {
        startPage();
        List<HqUserUnit> list = hqUserUnitService.selectHqUserUnitList(hqUserUnit);
        return getDataTable(list);
    }

    /**
     * 导出用户单位关联列表
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:export')")
    @Log(title = "用户单位关联", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, HqUserUnit hqUserUnit)
    {
        List<HqUserUnit> list = hqUserUnitService.selectHqUserUnitList(hqUserUnit);
        ExcelUtil<HqUserUnit> util = new ExcelUtil<HqUserUnit>(HqUserUnit.class);
        util.exportExcel(response, list, "用户单位关联数据");
    }

    /**
     * 获取用户单位关联详细信息
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(hqUserUnitService.selectHqUserUnitById(id));
    }

    /**
     * 新增用户单位关联
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:add')")
    @Log(title = "用户单位关联", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody HqUserUnit hqUserUnit)
    {
        return toAjax(hqUserUnitService.insertHqUserUnit(hqUserUnit));
    }

    /**
     * 修改用户单位关联
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:edit')")
    @Log(title = "用户单位关联", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody HqUserUnit hqUserUnit)
    {
        return toAjax(hqUserUnitService.updateHqUserUnit(hqUserUnit));
    }

    /**
     * 删除用户单位关联
     */
    @PreAuthorize("@ss.hasPermi('hq:user_unit:remove')")
    @Log(title = "用户单位关联", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(hqUserUnitService.deleteHqUserUnitByIds(ids));
    }
}
