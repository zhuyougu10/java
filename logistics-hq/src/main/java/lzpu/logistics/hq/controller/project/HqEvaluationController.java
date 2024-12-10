package lzpu.logistics.hq.controller.project;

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
import lzpu.logistics.hq.domain.HqEvaluation;
import lzpu.logistics.hq.service.IHqEvaluationService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 工程评价Controller
 *
 * @author lgt
 * @date 2024-12-10
 */
@Api(tags = "工程评价管理")
@RestController
@RequestMapping("/hq/evaluation")
public class HqEvaluationController extends BaseController {
    @Autowired
    private IHqEvaluationService hqEvaluationService;


    /**
     * 获取工程评价详细信息
     */
    @ApiOperation(value = "获取工程评价详细信息", notes = "根据主键查询工程评价详细信息")
    @GetMapping(value = "/{pjtNumber}")
    public R<HqEvaluation> getInfo(@PathVariable("pjtNumber") String pjtNumber) {
        return R.ok(hqEvaluationService.selectHqEvaluationByNumber(pjtNumber));
    }

    /**
     * 新增工程评价
     */
    @ApiOperation(value = "新增工程评价", notes = "新增工程评价信息")
    @Log(title = "工程评价", businessType = BusinessType.INSERT)
    @PostMapping
    public R add(@RequestBody HqEvaluation hqEvaluation) {
        return R.toAjax(hqEvaluationService.insertHqEvaluation(hqEvaluation));
    }

    /**
     * 修改工程评价
     */
    @ApiOperation(value = "修改工程评价", notes = "修改工程评价信息")
    @Log(title = "工程评价", businessType = BusinessType.UPDATE)
    @PutMapping
    public R edit(@RequestBody HqEvaluation hqEvaluation) {
        return R.toAjax(hqEvaluationService.updateHqEvaluation(hqEvaluation));
    }

}
