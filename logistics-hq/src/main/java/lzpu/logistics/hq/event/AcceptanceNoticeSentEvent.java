package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCheck;
import org.springframework.context.ApplicationEvent;

/**
 * 发送验收通知事件
 */
public class AcceptanceNoticeSentEvent extends ApplicationEvent {

    private final HqCheck check;

    public AcceptanceNoticeSentEvent(Object source, HqCheck check) {
        super(source);
        this.check = check;
    }

    public HqCheck getCheck() {
        return check;
    }
} 