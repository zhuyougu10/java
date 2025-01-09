package lzpu.logistics.hq.schedule;

import lzpu.logistics.hq.aspect.TodoAspect;
import lzpu.logistics.hq.schedule.dao.ProjectScheduleInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 该类用于独立管理有关项目的定时任务与状态维护功能，
 * 原先位于 TodoAspect 中的相应方法可被抽取至此类。
 */
@Component
@EnableScheduling
public class ProjectScheduleManager {

    @Autowired
    private TodoAspect todoAspect;
    // 使用 ConcurrentHashMap 存储项目信息
    private final ConcurrentHashMap<String, ProjectScheduleInfo> projectInfoMap = new ConcurrentHashMap<>();

    /**
     * 每天 0 点执行定时任务
     */
@Scheduled(cron = "0 0 0 * * ?")
public void scheduledSubmitWorkRecords() {
    LocalDateTime now = LocalDateTime.now();
    projectInfoMap.forEach((pjtNumber, info) -> {
        if (info.isSubmitActive() && info.getLastExecutionTime().plusDays(7).isBefore(now)) {
            todoAspect.submitWorkRecords(pjtNumber);
            info.setLastExecutionTime(now);
        }
    });
}

    /**
     * 停止项目定时任务
     */
    public void stopProject(String pjtNumber) {
        projectInfoMap.remove(pjtNumber);
    }

    /**
     * 更新项目状态
     */
    public void updateProjectStatus(String pjtNumber, boolean active) {
        ProjectScheduleInfo info = projectInfoMap.get(pjtNumber);
        if (info != null) {
            info.setSubmitActive(active);
        }
    }

    /**
     * 获取指定项目的调度信息
     */
    public ProjectScheduleInfo getProjectInfo(String pjtNumber) {
        return projectInfoMap.get(pjtNumber);
    }

    /**
     * 检查项目是否处于活动状态
     */
    public boolean isProjectActive(String pjtNumber) {
        ProjectScheduleInfo info = projectInfoMap.get(pjtNumber);
        return info != null && info.isSubmitActive();
    }

    /**
     * 获取所有处于活动状态的项目编号
     */
    public List<String> getActiveProjects() {
        return projectInfoMap.entrySet().stream()
                .filter(entry -> entry.getValue().isSubmitActive())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 获取项目最后一次执行定时任务的时间
     */
    public LocalDateTime getLastExecutionTime(String pjtNumber) {
        ProjectScheduleInfo info = projectInfoMap.get(pjtNumber);
        return info != null ? info.getLastExecutionTime() : null;
    }

    /**
     * 对外提供的访问方式，用于添加或更新项目的调度信息。
     * 根据业务需求，可在调用点插入或修改项目的具体信息。
     */
    public void addOrUpdateProjectInfo(ProjectScheduleInfo info) {
        projectInfoMap.put(info.getPjtNumber(), info);
    }
}
