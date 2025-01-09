package lzpu.logistics.hq.schedule.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectScheduleInfo {
    /**
     * 项目编号
     */
    private String pjtNumber;
    /**
     * 上次执行时间
     */
    private LocalDateTime lastExecutionTime;
    /**
     * 提交推送是否激活
     */
    private boolean submitActive;
    /**
     * 验收推送是否激活
     */
    private boolean checkActive;
    /**
     * 监督用户ID
     */
    private Long supervisorUserId;
    /**
     * 负责人ID
     */
    private Long principalId;
    /**
     * 经理ID
     */
    private Long managerId;
    /**
     * 项目ID
     */
    private Long projId;
    /**
     * 待办id
     */
    private Long todoId;
}
