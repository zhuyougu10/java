package lzpu.logistics.hq.schedule;

import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.hq.aspect.TodoAspect;
import lzpu.logistics.hq.schedule.dao.ProjectScheduleInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.temporal.ChronoUnit;

/**
 * 该类用于独立管理有关项目的定时任务与状态维护功能，
 * 原先位于 TodoAspect 中的相应方法可被抽取至此类。
 */
@Component
@EnableScheduling
public class ProjectScheduleManager {

    @Autowired
    private TodoAspect todoAspect;

    @Autowired
    private RedisCache redisCache;

    private static final String PROJECT_INFO_KEY_PREFIX = "project:info:";

    /**
     * 每天 0 点执行定时任务
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void executeDailyTasks() {
        executeScheduledTasks();
        executeAcceptanceReminderTasks();
    }

    /**
     * 每7天执行检查项目是否需要提交工作记录
     */
    private void executeScheduledTasks() {
        // 获取当前日期和时间
        LocalDateTime now = LocalDateTime.now();
        // 获取所有项目编号
        Set<String> projectKeys = (Set<String>) redisCache.keys(PROJECT_INFO_KEY_PREFIX + "*");
        for (String projectKey : projectKeys) {
            ProjectScheduleInfo info = redisCache.getCacheObject(projectKey);
            if (info != null && info.isSubmitActive() && info.getLastExecutionTime().plusDays(7).isBefore(now)) {
                // 提交工作记录
                todoAspect.submitWorkRecords(info.getPjtNumber());
                // 更新最后一次执行时间
                info.setLastExecutionTime(now);
                redisCache.setCacheObject(projectKey, info);
            }
        }
    }

    /**
     * 执行验收提醒任务
     * 该方法用于遍历项目信息映射，并根据最后执行时间向用户发送验收提醒
     */
    public void executeAcceptanceReminderTasks() {
        // 获取当前日期和时间
        LocalDateTime now = LocalDateTime.now();
        // 获取所有项目编号
        Set<String> projectKeys = (Set<String>) redisCache.keys(PROJECT_INFO_KEY_PREFIX + "*");
        for (String projectKey : projectKeys) {
            ProjectScheduleInfo info = redisCache.getCacheObject(projectKey);
            if (info != null && info.isCheckActive()) {
                long daysSinceLastExecution = ChronoUnit.DAYS.between(info.getLastExecutionTime(), now);
                if (daysSinceLastExecution == 16 || daysSinceLastExecution == 23 || daysSinceLastExecution == 30 ||
                        (daysSinceLastExecution > 30 && (daysSinceLastExecution - 30) % 2 == 0)) {
                    // 发送验收提醒并更新最后执行时间
                    todoAspect.acceptanceReminder(info.getPjtNumber());
                    info.setLastExecutionTime(now);
                    redisCache.setCacheObject(projectKey, info);
                }
            }
        }
    }

    /**
     * 停止项目定时任务
     */
    public void stopProject(String pjtNumber) {
        redisCache.deleteObject(PROJECT_INFO_KEY_PREFIX + pjtNumber);
    }

    /**
     * 更新项目状态
     */
    public void updateProjectStatus(String pjtNumber, boolean active) {
        ProjectScheduleInfo info = redisCache.getCacheObject(PROJECT_INFO_KEY_PREFIX + pjtNumber);
        if (info != null) {
            info.setSubmitActive(active);
            redisCache.setCacheObject(PROJECT_INFO_KEY_PREFIX + pjtNumber, info);
        }
    }

    /**
     * 获取指定项目的调度信息
     */
    public ProjectScheduleInfo getProjectInfo(String pjtNumber) {
        return redisCache.getCacheObject(PROJECT_INFO_KEY_PREFIX + pjtNumber);
    }

    /**
     * 检查项目是否处于活动状态
     */
    public boolean isProjectActive(String pjtNumber) {
        ProjectScheduleInfo info = redisCache.getCacheObject(PROJECT_INFO_KEY_PREFIX + pjtNumber);
        return info != null && info.isSubmitActive();
    }

    /**
     * 获取所有处于活动状态的项目编号
     */
    public List<String> getActiveProjects() {
        Set<String> projectKeys = (Set<String>) redisCache.keys(PROJECT_INFO_KEY_PREFIX + "*");
        return projectKeys.stream()
                .map(key -> key.replace(PROJECT_INFO_KEY_PREFIX, ""))
                .collect(Collectors.toList());
    }

    /**
     * 获取项目最后一次执行定时任务的时间
     */
    public LocalDateTime getLastExecutionTime(String pjtNumber) {
        ProjectScheduleInfo info = redisCache.getCacheObject(PROJECT_INFO_KEY_PREFIX + pjtNumber);
        return info != null ? info.getLastExecutionTime() : null;
    }

    /**
     * 对外提供的访问方式，用于添加或更新项目的调度信息。
     * 根据业务需求，可在调用点插入或修改项目的具体信息。
     */
    public void addOrUpdateProjectInfo(ProjectScheduleInfo info) {
        redisCache.setCacheObject(PROJECT_INFO_KEY_PREFIX + info.getPjtNumber(), info);
    }
}
