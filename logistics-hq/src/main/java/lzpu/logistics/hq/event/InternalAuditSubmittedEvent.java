package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqSettlementReview;
import org.springframework.context.ApplicationEvent;

/**
 * 内审提交审核事件
 */
public class InternalAuditSubmittedEvent extends ApplicationEvent {

    private final HqSettlementReview settlementReview;

    public InternalAuditSubmittedEvent(Object source, HqSettlementReview settlementReview) {
        super(source);
        this.settlementReview = settlementReview;
    }

    public HqSettlementReview getSettlementReview() {
        return settlementReview;
    }
} 