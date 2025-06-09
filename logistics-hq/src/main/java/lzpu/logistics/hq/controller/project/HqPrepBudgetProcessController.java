package lzpu.logistics.hq.controller.project;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lzpu.logistics.common.core.page.TableDataInfo;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.aspect.TodoAspect;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.domain.vo.PostVO;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.hq.service.IHqUserService;
import lzpu.logistics.hq.domain.vo.ProjectSignVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.R;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;

/**
 * 编制预算审批过程Controller
 *
 * @author lgt
 * @date 2024-11-23
 */
@RestController
@RequestMapping("/hq/process")
@Api(tags = "编制预算审批过程管理")
public class HqPrepBudgetProcessController extends BaseController {
    @Autowired
    private IHqPrepBudgetProcessService hqPrepBudgetProcessService;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private IHqUserService hqUserService;
    @Autowired
    private TodoAspect todoAspect;

    @ApiOperation(value = "根据项目编号查询未处理流程")
    @GetMapping("/{pjtNumber}")
    public R<HqPrepBudgetProcess> selectAllByPjtNumber(@PathVariable String pjtNumber) {
        return R.ok(hqPrepBudgetProcessService.selectAllByPjtNumber(pjtNumber));
    }

    @ApiOperation(value = "根据项目编号查询项目审批流程")
    @GetMapping("/flow/{pjtNumber}")
    public R<List<HqPrepBudgetProcess>> selectProjectFlowWithUsers(@PathVariable String pjtNumber) {
        return R.ok(hqPrepBudgetProcessService.selectProjectFlowWithUsers(pjtNumber));
    }

    @ApiOperation(value = "审批流程")
    @PutMapping("/approval")
    @Transactional
    public R approval(@RequestBody ApprovalDTO approvalDTO) {
        HqPrepBudgetProcess process = hqPrepBudgetProcessService.selectById(approvalDTO.getProcId());
        HqProjects project = hqPrepBudgetProcessService.getProjectByNumber(process.getPjtNumber());
        if (process.getProcName() == 2 && project.getPjtType() == 1) {
            if (!SecurityUtils.hasRole("school")) {
                throw new RuntimeException("你无权审批");
            }
            if (Objects.equals(project.getPrincipalId(), getUserId())) {
                throw new RuntimeException("项目负责人不能审批");
            }
            List<Long> okIdUsers = redisCache.getCacheList("agree:ok:" + approvalDTO.getProcId().toString());
            if (okIdUsers != null && okIdUsers.contains(getUserId())) {
                throw new RuntimeException("您已同意，不能审批");
            }
            List<Long> noIdUsers = redisCache.getCacheList("agree:no:" + approvalDTO.getProcId().toString());
            if (okIdUsers != null && noIdUsers.contains(getUserId())) {
                throw new RuntimeException("您已否决，不能审批");
            }

            if (approvalDTO.getIsAgree() == 1) {
                HqPrepBudgetProcess budgetProcess = new HqPrepBudgetProcess();
                budgetProcess.setProcId(process.getProcId());
                String approvalDep = process.getApprovalDep();
                String dep = approvalDep != null ? approvalDep + "," + getLoginUser().getUser().getNickName() : getLoginUser().getUser().getNickName();
                budgetProcess.setApprovalDep(dep);
                hqPrepBudgetProcessService.updateApprovalUser(budgetProcess);

                ArrayList<Long> okIds = new ArrayList<>();
                okIds.add(getUserId());
                redisCache.setCacheList("agree:ok:" + approvalDTO.getProcId().toString(), okIds);
            } else {
                ArrayList<Long> noIds = new ArrayList<>();
                noIds.add(getUserId());
                redisCache.setCacheList("agree:no:" + approvalDTO.getProcId().toString(), noIds);
            }
            todoAspect.completeTodo(getUserId(), project.getId(), "1" + process.getProcName());

            okIdUsers = redisCache.getCacheList("agree:ok:" + approvalDTO.getProcId().toString());
            List<PostVO> posts = new ArrayList<>();
            if (okIdUsers != null && !okIdUsers.isEmpty()) {
                posts = hqUserService.getPostsByUserIds(okIdUsers);
                logger.info("posts:{}", posts);
            }
            int totalCount = posts.size();
            int smallIdCount = (int) posts.stream()
                    .filter(post -> post.getPostId() != null && post.getPostId() < 4L)
                    .count();
            if (totalCount < 3 || smallIdCount == 0) {
                return R.ok();
            }
            redisCache.deleteObject("agree:ok:" + approvalDTO.getProcId().toString());
        }
        return R.toAjax(hqPrepBudgetProcessService.approval(approvalDTO));
    }


    @PutMapping("/updateUserId")
    @ApiOperation(value = "部门审批修改审批人")
    @PreAuthorize("@ss.hasAnyRoles('school')")
    public R updateApprovalUserId(@RequestParam("procId") Long procId, @RequestParam("userId") Long approvalUserId) {
        return R.toAjax(hqPrepBudgetProcessService.updateApprovalUserId(procId, approvalUserId));
    }

    @ApiOperation(value = "项目会签列表")
    @GetMapping("/getProjectSignList")
    public TableDataInfo<ProjectSignVO> getProjectSignList(int isSign) {
        startPage();
        return getDataTable(hqPrepBudgetProcessService.getProjectSignList(isSign));
    }

    @ApiOperation(value = "获取审批所需的剩余同意数量信息")
    @GetMapping("/approval/remaining-count/{procId}")
    public R<Map<String, Integer>> getApprovalRemainingCount(@PathVariable Long procId) {
        Map<String, Integer> result = new HashMap<>();
        
        // 获取流程信息
        HqPrepBudgetProcess process = hqPrepBudgetProcessService.selectById(procId);
        if (process == null) {
            throw new RuntimeException("流程不存在");
        }
        
        // 获取项目信息
        HqProjects project = hqPrepBudgetProcessService.getProjectByNumber(process.getPjtNumber());
        if (project == null) {
            throw new RuntimeException("项目不存在");
        }
        
        // 只有一般项目的预算编制阶段需要计算
        if (process.getProcName() == 2 && project.getPjtType() == 1) {
            // 获取已同意的用户列表
            List<Long> okIdUsers = redisCache.getCacheList("agree:ok:" + procId.toString());
            
            // 计算已同意的用户数量和高级管理人员数量
            int totalApproved = 0;
            int seniorApproved = 0;
            
            if (okIdUsers != null && !okIdUsers.isEmpty()) {
                totalApproved = okIdUsers.size();
                List<PostVO> posts = hqUserService.getPostsByUserIds(okIdUsers);
                seniorApproved = (int) posts.stream()
                        .filter(post -> post.getPostId() != null && post.getPostId() < 4L)
                        .count();
            }
            
            // 计算还需要的总人数和高级管理人员数量
            int totalNeeded = Math.max(0, 3 - totalApproved);
            int seniorNeeded = seniorApproved > 0 ? 0 : 1;
            
            result.put("totalNeeded", totalNeeded);
            result.put("seniorNeeded", seniorNeeded);
            result.put("totalApproved", totalApproved);
            result.put("seniorApproved", seniorApproved);
        } else {
            // 其他类型的流程不需要多人审批
            result.put("totalNeeded", 0);
            result.put("seniorNeeded", 0);
            result.put("totalApproved", 0);
            result.put("seniorApproved", 0);
        }
        
        return R.ok(result);
    }

}
