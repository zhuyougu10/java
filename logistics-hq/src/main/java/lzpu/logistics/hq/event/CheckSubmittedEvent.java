package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCheck;
import org.springframework.context.ApplicationEvent;

/**
 * 施工方提交验收申请事件
 */
public class CheckSubmittedEvent extends ApplicationEvent {

    private final HqCheck check;

    public CheckSubmittedEvent(Object source, HqCheck check) {
        super(source);
        this.check = check;
    }

    public HqCheck getCheck() {
        return check;
    }
} 