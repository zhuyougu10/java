package lzpu.logistics.hq.schedule.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectScheduleInfo {
    private String pjtNumber;
    private LocalDateTime lastExecutionTime;
    private boolean submitActive;
    private boolean checkActive;
    private Long supervisorUserId;
    private Long principalId;
    private Long managerId;
    private Long projId;
}
