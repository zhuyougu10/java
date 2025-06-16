package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqSettlementReview;
import org.springframework.context.ApplicationEvent;

/**
 * 提交结算审核事件
 */
public class SettlementReviewSubmittedEvent extends ApplicationEvent {

    private final HqSettlementReview settlementReview;

    public SettlementReviewSubmittedEvent(Object source, HqSettlementReview settlementReview) {
        super(source);
        this.settlementReview = settlementReview;
    }

    public HqSettlementReview getSettlementReview() {
        return settlementReview;
    }
} 