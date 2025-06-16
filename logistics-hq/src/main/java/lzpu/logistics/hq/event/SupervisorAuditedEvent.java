package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCheck;
import org.springframework.context.ApplicationEvent;

/**
 * 监理审核完成事件
 */
public class SupervisorAuditedEvent extends ApplicationEvent {

    private final HqCheck check;

    public SupervisorAuditedEvent(Object source, HqCheck check) {
        super(source);
        this.check = check;
    }

    public HqCheck getCheck() {
        return check;
    }
} 