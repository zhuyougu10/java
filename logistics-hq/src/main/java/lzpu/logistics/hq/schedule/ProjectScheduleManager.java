//package lzpu.logistics.hq.schedule;
//
//import lzpu.logistics.common.core.redis.RedisCache;
//
//import lzpu.logistics.hq.aspect.TodoAspect;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.scheduling.annotation.EnableScheduling;
//import org.springframework.stereotype.Component;
//
//@Component
//@EnableScheduling
//public class ProjectScheduleManager {
//    // 在Redis中存储执行状态的键定义
//    private static final String WORK_RECORD_LAST_EXECUTED = "schedule:workRecord:lastExecuted";
//    private static final String WORK_RECORD_STOP_FLAG = "schedule:workRecord:stopFlag";
//
//    @Autowired
//    private RedisCache redisCache;
//    @Autowired
//    private TodoAspect todoAspect;
//
//    @Scheduled(cron = "0 0 9 * * ?")
//    public void executeDailyTasks() {
//        WorkTiming();
//    }
//
//    private void WorkTiming() {
//        // 如果存在停止标志则直接返回
//        if (Boolean.TRUE.equals(redisCache.getCacheObject(WORK_RECORD_STOP_FLAG))) {
//            return;
//        }
//
//        // 获取上次执行时间
//        Long lastExecuted = redisCache.getCacheObject(WORK_RECORD_LAST_EXECUTED);
//        long currentTime = System.currentTimeMillis();
//
//        /* 执行条件判断 */
//        if (lastExecuted != null) {
//            // 计算时间间隔（单位：天）
//            long intervalDays = (currentTime - lastExecuted) / (1000 * 60 * 60 * 24);
//
//            // 满足7天间隔时执行
//            if (intervalDays >= 7) {
//                todoAspect.workRecord();
//                redisCache.setCacheObject(WORK_RECORD_LAST_EXECUTED, currentTime);
//            }
//        }
//    }
//
//
//    /**
//     * 手动停止定时任务
//     */
//    public void stopWorkRecordSchedule() {
//        redisCache.setCacheObject(WORK_RECORD_STOP_FLAG, true);
//        redisCache.deleteObject(WORK_RECORD_LAST_EXECUTED);
//    }
//}
//
