package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCheck;
import org.springframework.context.ApplicationEvent;

/**
 * 施工方完成整改事件
 */
public class RectificationCompletedEvent extends ApplicationEvent {

    private final HqCheck check;

    public RectificationCompletedEvent(Object source, HqCheck check) {
        super(source);
        this.check = check;
    }

    public HqCheck getCheck() {
        return check;
    }
} 