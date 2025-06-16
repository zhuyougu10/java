package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqProjectChange;
import org.springframework.context.ApplicationEvent;

/**
 * 项目变更审核完成事件
 */
public class ProjectChangeAuditedEvent extends ApplicationEvent {

    private final HqProjectChange projectChange;

    public ProjectChangeAuditedEvent(Object source, HqProjectChange projectChange) {
        super(source);
        this.projectChange = projectChange;
    }

    public HqProjectChange getProjectChange() {
        return projectChange;
    }
} 