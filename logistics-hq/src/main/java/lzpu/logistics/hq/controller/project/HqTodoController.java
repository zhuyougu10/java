package lzpu.logistics.hq.controller.project;

import java.util.HashMap;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

import io.swagger.annotations.ApiParam;
import org.apache.ibatis.annotations.Param;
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
import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.common.utils.poi.ExcelUtil;
import lzpu.logistics.common.core.page.TableDataInfo;

/**
 * 待办任务Controller
 *
 * @author lgt
 * @date 2025-01-07
 */
@Api(tags = "待办任务管理")
@RestController
@RequestMapping("/hq/todo")
public class HqTodoController extends BaseController {
    @Autowired
    private IHqTodoService hqTodoService;

    /**
     * 查询待办任务列表
     */
    @ApiOperation("查询待办任务列表")
    @GetMapping("/list")
    public TableDataInfo<HqTodo> list(HqTodo hqTodo) {
        hqTodo.setUserId(getUserId());
        startPage();
        List<HqTodo> list = hqTodoService.selectHqTodoList(hqTodo);
        return getDataTable(list);
    }

    @ApiOperation("新增待办任务")
    @PostMapping
    public R add(@RequestBody HqTodo hqTodo) {
        return R.toAjax(hqTodoService.insertHqTodo(hqTodo));
    }

    @ApiOperation("完成待办任务")
    @PutMapping("/finish/{id}")
    public R finish(@PathVariable("id") Long id) {
        return R.toAjax(hqTodoService.lambdaUpdate().eq(HqTodo::getId, id).set(HqTodo::getStatus, 1));
    }

    @PutMapping("/{id}")
    public R edit(@PathVariable Long id) {
        return R.toAjax(hqTodoService.lambdaUpdate().eq(HqTodo::getId, id).set(HqTodo::getStatus, 1));
    }

    @GetMapping("/count")
    public R<HashMap<String, Integer>> count() {
        return R.ok(hqTodoService.todoCount(getUserId()));
    }
}
