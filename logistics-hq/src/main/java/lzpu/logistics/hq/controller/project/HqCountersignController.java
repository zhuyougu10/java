package lzpu.logistics.hq.controller.project;

import java.util.List;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.hq.domain.dto.SignDTO;
import lzpu.logistics.hq.domain.dto.StartDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.hq.domain.HqCountersign;
import lzpu.logistics.hq.service.IHqCountersignService;

/**
 * 合同会签信息Controller
 *
 * @author lgt
 * @date 2024-11-26
 */
@RestController
@RequestMapping("/hq/countersign")
@Api(tags = "合同会签信息管理")
public class HqCountersignController extends BaseController {
    @Autowired
    private IHqCountersignService hqCountersignService;

    @GetMapping("/signing/{pjtNumber}")
    @ApiOperation(value = "根据项目查询会签信息")
    public R<List<HqCountersign>> signing(@PathVariable String pjtNumber) {
        return R.ok(hqCountersignService.selectHqCountersignList(new HqCountersign() {
            {
                setPjtNumber(pjtNumber);
            }
        }));
    }

    @PostMapping("/parallel")
    @ApiOperation(value = "会签流程")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R parallel(@RequestBody SignDTO signDTO) {
        return R.toAjax(hqCountersignService.parallel(signDTO));
    }

    @ApiOperation(value = "发送开工通知", notes = "如果是项目负责人则是发送开工通知，如果是施工方或监理方则是开工")
    @PostMapping("/start")
    @PreAuthorize("@ss.hasAnyRoles('school,construction')")
    public R start(@RequestBody StartDTO startDTO) {
        return R.toAjax(hqCountersignService.start(startDTO));
    }

    @GetMapping("/{pjtNumber}")
    @ApiOperation("根据项目编号查询会签信息")
    public R<HqCountersign> selectHqCountersignByPjtNumber(@PathVariable String pjtNumber) {
        return R.toAjax(hqCountersignService.selectHqCountersignByPjtNumber(pjtNumber));
    }
}
