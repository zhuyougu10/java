package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqShigoongAppr;
import org.springframework.context.ApplicationEvent;

/**
 * 施工方提交整改/工作记录事件
 */
public class RectificationSubmittedEvent extends ApplicationEvent {

    private final HqShigoongAppr shigoongAppr;

    public RectificationSubmittedEvent(Object source, HqShigoongAppr shigoongAppr) {
        super(source);
        this.shigoongAppr = shigoongAppr;
    }

    public HqShigoongAppr getShigoongAppr() {
        return shigoongAppr;
    }
} 