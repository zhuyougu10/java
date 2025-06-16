package lzpu.logistics.hq.event;

import lombok.Getter;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import org.springframework.context.ApplicationEvent;

/**
 * 预算流程审批完成事件
 */
@Getter
public class HqPrepBudgetProcessApprovedEvent extends ApplicationEvent {
    private final HqProjects project;
    private final HqPrepBudgetProcess currentProcess;
    private final HqPrepBudgetProcess nextProcess;

    public HqPrepBudgetProcessApprovedEvent(Object source, HqProjects project, HqPrepBudgetProcess currentProcess, HqPrepBudgetProcess nextProcess) {
        super(source);
        this.project = project;
        this.currentProcess = currentProcess;
        this.nextProcess = nextProcess;
    }

}
