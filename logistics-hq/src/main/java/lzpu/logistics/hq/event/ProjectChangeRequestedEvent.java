package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqProjectChange;
import org.springframework.context.ApplicationEvent;

/**
 * 项目变更申请事件
 */
public class ProjectChangeRequestedEvent extends ApplicationEvent {

    private final HqProjectChange projectChange;

    public ProjectChangeRequestedEvent(Object source, HqProjectChange projectChange) {
        super(source);
        this.projectChange = projectChange;
    }

    public HqProjectChange getProjectChange() {
        return projectChange;
    }
} 