package lzpu.logistics.hq.event;

import lzpu.logistics.hq.domain.HqEvaluation;
import org.springframework.context.ApplicationEvent;

/**
 * 工程评价完成事件
 * 注意：在旧逻辑中，该事件由删除评价触发
 */
public class EngineeringEvaluatedEvent extends ApplicationEvent {

    private final HqEvaluation evaluation;

    public EngineeringEvaluatedEvent(Object source, HqEvaluation evaluation) {
        super(source);
        this.evaluation = evaluation;
    }

    public HqEvaluation getEvaluation() {
        return evaluation;
    }
} 