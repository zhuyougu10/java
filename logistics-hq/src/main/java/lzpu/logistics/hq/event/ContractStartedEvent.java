package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCountersign;
import lzpu.logistics.hq.domain.HqProjects;
import org.springframework.context.ApplicationEvent;

/**
 * 合同会签启动事件
 */
public class ContractStartedEvent extends ApplicationEvent {

    private final HqCountersign countersign;
    private final HqProjects project;

    public ContractStartedEvent(Object source, HqCountersign countersign, HqProjects project) {
        super(source);
        this.countersign = countersign;
        this.project = project;
    }

    public HqCountersign getCountersign() {
        return countersign;
    }

    public HqProjects getProject() {
        return project;
    }
} 