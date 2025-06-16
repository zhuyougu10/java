package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqProjects;
import org.springframework.context.ApplicationEvent;

/**
 * 项目点击完工事件
 */
public class ProjectFinishedEvent extends ApplicationEvent {

    private final HqProjects project;

    public ProjectFinishedEvent(Object source, HqProjects project) {
        super(source);
        this.project = project;
    }

    public HqProjects getProject() {
        return project;
    }
} 