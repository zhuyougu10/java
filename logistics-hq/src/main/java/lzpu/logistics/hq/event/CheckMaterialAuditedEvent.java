package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqCheck;
import org.springframework.context.ApplicationEvent;

/**
 * 材料审核事件（特指审核不通过，要求重新申请）
 */
public class CheckMaterialAuditedEvent extends ApplicationEvent {

    private final HqCheck check;

    public CheckMaterialAuditedEvent(Object source, HqCheck check) {
        super(source);
        this.check = check;
    }

    public HqCheck getCheck() {
        return check;
    }
} 