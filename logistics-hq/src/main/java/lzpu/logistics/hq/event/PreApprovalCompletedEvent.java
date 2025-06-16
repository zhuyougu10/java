package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import org.springframework.context.ApplicationEvent;

/**
 * 事前审批完成事件
 */
public class PreApprovalCompletedEvent extends ApplicationEvent {

    private final HqPreApprovalInfo preApprovalInfo;

    public PreApprovalCompletedEvent(Object source, HqPreApprovalInfo preApprovalInfo) {
        super(source);
        this.preApprovalInfo = preApprovalInfo;
    }

    public HqPreApprovalInfo getPreApprovalInfo() {
        return preApprovalInfo;
    }
} 