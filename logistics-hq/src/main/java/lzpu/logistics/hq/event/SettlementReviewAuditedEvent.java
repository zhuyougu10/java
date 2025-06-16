package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqSettlementReview;
import org.springframework.context.ApplicationEvent;

/**
 * 结算审核完成事件
 */
public class SettlementReviewAuditedEvent extends ApplicationEvent {

    private final HqSettlementReview settlementReview;

    public SettlementReviewAuditedEvent(Object source, HqSettlementReview settlementReview) {
        super(source);
        this.settlementReview = settlementReview;
    }

    public HqSettlementReview getSettlementReview() {
        return settlementReview;
    }
} 