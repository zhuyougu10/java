package lzpu.logistics.hq.aspect;

import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import lzpu.logistics.hq.service.IHqProjectsService;
import lzpu.logistics.hq.service.IHqTodoService;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.JoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TodoAspect {
    @Autowired
    private IHqProjectsService projectsService;

    @Autowired
    private IHqTodoService hqTodoService;
    @Autowired
    private IHqPrepBudgetProcessService prepBudgetProcessService;

    // 定义切点
    @Pointcut("execution(* lzpu.logistics.hq.service.impl.HqPrepBudgetProcessServiceImpl.approval(..))")
    public void preApprovalPointcut() {
    }

    @AfterReturning(pointcut = "preApprovalPointcut()", returning = "result")
    public void preApprovalPending(JoinPoint joinPoint, Object result) {
        HqPrepBudgetProcess process = (HqPrepBudgetProcess) result;
        HqProjects project = getProjectByNumber(process.getPjtNumber());
        if (project != null && process.getLastProcId() != -1 && process.getProcName() != 1) {
            HqTodo hqTodo = new HqTodo();
            hqTodo.setProjId(project.getId());
            hqTodo.setUserId(process.getApprovalUserId());
            hqTodo.setContent("编制预算");
            hqTodoService.save(hqTodo);
        }

    }

    public HqProjects getProjectByNumber(String pjtNumber) {
        return projectsService.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(pjtNumber);
        }}).get(0);
    }

}
