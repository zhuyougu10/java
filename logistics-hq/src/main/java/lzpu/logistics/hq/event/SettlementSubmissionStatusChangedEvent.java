package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqSettlementReview;
import org.springframework.context.ApplicationEvent;

/**
 * 结算送审状态变更事件
 */
public class SettlementSubmissionStatusChangedEvent extends ApplicationEvent {

    private final HqSettlementReview settlementReview;

    public SettlementSubmissionStatusChangedEvent(Object source, HqSettlementReview settlementReview) {
        super(source);
        this.settlementReview = settlementReview;
    }

    public HqSettlementReview getSettlementReview() {
        return settlementReview;
    }
}
