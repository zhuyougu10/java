package lzpu.logistics.hq.schedule;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.hq.service.IHqMonitoringService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 监控定时任务调度器
 *
 * @author lgt
 * @date 2024-12-20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MonitoringScheduler {

    private final IHqMonitoringService monitoringService;

    /**
     * 更新监控状态定时任务
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void updateMonitoringStatus() {
        try {
            log.info("开始执行监控状态更新定时任务");
            int updateCount = monitoringService.updateMonitoringStatus();
            log.info("监控状态更新完成，更新记录数: {}", updateCount);
        } catch (Exception e) {
            log.error("监控状态更新定时任务执行失败", e);
        }
    }

    /**
     * 检查并发送监控提醒定时任务
     * 每天上午9点执行
     */
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkAndSendReminders() {
        try {
            log.info("开始执行监控提醒检查定时任务");
            int reminderCount = monitoringService.checkAndSendMonitoringReminders();
            log.info("监控提醒检查完成，发送提醒数: {}", reminderCount);
        } catch (Exception e) {
            log.error("监控提醒检查定时任务执行失败", e);
        }
    }
}
