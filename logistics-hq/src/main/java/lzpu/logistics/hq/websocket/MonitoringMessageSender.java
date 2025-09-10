package lzpu.logistics.hq.websocket;

import com.alibaba.fastjson2.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.hq.domain.HqProjectMonitoring;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 监控消息推送服务
 *
 * @author lgt
 * @date 2024-12-20
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MonitoringMessageSender {

    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 向指定用户发送监控更新消息
     *
     * @param userId 用户ID
     * @param messageType 消息类型
     */
    public void sendMonitoringUpdateToUser(String userId, String messageType) {
        try {
            Message message = new Message();
            
            Map<String, Object> data = new HashMap<>();
            data.put("type", messageType);
            data.put("timestamp", System.currentTimeMillis());
            
            message.setMessage(JSON.toJSONString(data));
            
            String destination = "/user/" + userId + "/queue/monitoring";
            messagingTemplate.convertAndSend(destination, message);
            
            log.info("发送监控更新消息给用户 {}: {}", userId, messageType);
        } catch (Exception e) {
            log.error("发送监控更新消息失败", e);
        }
    }

    /**
     * 向所有科长用户广播监控更新消息
     *
     * @param messageType 消息类型
     */
    public void broadcastToChiefs(String messageType) {
        try {
            Message message = new Message();
            
            Map<String, Object> data = new HashMap<>();
            data.put("type", messageType);
            data.put("timestamp", System.currentTimeMillis());
            
            message.setMessage(JSON.toJSONString(data));
            
            // 向科长角色广播 (假设科长用户类型为 school)
            String destination = "/topic/monitoring/chiefs";
            messagingTemplate.convertAndSend(destination, message);
            
            log.info("向所有科长广播监控更新消息: {}", messageType);
        } catch (Exception e) {
            log.error("广播监控更新消息失败", e);
        }
    }

    /**
     * 发送紧急提醒消息
     *
     * @param monitoring 监控对象
     */
    public void sendUrgentReminder(HqProjectMonitoring monitoring) {
        try {
            Message message = new Message();
            
            Map<String, Object> data = new HashMap<>();
            data.put("type", "URGENT_REMINDER");
            data.put("timestamp", System.currentTimeMillis());
            data.put("projectId", monitoring.getProjectId());
            data.put("projectName", monitoring.getProject() != null ? monitoring.getProject().getName() : "");
            data.put("nodeLabel", monitoring.getNodeLabel());
            data.put("plannedDate", monitoring.getPlannedDate());
            
            message.setMessage(JSON.toJSONString(data));
            
            // 发送给项目负责人
            if (monitoring.getProject() != null && monitoring.getProject().getPrincipalId() != null) {
                String userDestination = "/user/" + monitoring.getProject().getPrincipalId() + "/queue/monitoring";
                messagingTemplate.convertAndSend(userDestination, message);
            }
            
            // 同时向科长广播
            String chiefDestination = "/topic/monitoring/chiefs";
            messagingTemplate.convertAndSend(chiefDestination, message);
            
            log.info("发送紧急提醒消息: 项目 {} 的 {} 环节即将超时", 
                monitoring.getProject() != null ? monitoring.getProject().getName() : monitoring.getProjectId(), 
                monitoring.getNodeLabel());
        } catch (Exception e) {
            log.error("发送紧急提醒消息失败", e);
        }
    }

    /**
     * 发送申诉提交通知
     *
     * @param appealId 申诉ID
     * @param projectName 项目名称
     * @param nodeLabel 节点名称
     * @param appealerName 申诉人姓名
     */
    public void sendAppealSubmittedNotification(Long appealId, String projectName, String nodeLabel, String appealerName) {
        try {
            Message message = new Message();
            
            Map<String, Object> data = new HashMap<>();
            data.put("type", "APPEAL_SUBMITTED");
            data.put("timestamp", System.currentTimeMillis());
            data.put("appealId", appealId);
            data.put("projectName", projectName);
            data.put("nodeLabel", nodeLabel);
            data.put("appealerName", appealerName);
            
            message.setMessage(JSON.toJSONString(data));
            
            // 通知所有科长
            String destination = "/topic/monitoring/chiefs";
            messagingTemplate.convertAndSend(destination, message);
            
            log.info("发送申诉提交通知: {} 提交了项目 {} 的 {} 环节申诉", appealerName, projectName, nodeLabel);
        } catch (Exception e) {
            log.error("发送申诉提交通知失败", e);
        }
    }

    /**
     * 发送申诉审批结果通知
     *
     * @param appealId 申诉ID
     * @param projectName 项目名称
     * @param nodeLabel 节点名称
     * @param appealStatus 申诉状态
     * @param appealerId 申诉人ID
     */
    public void sendAppealResultNotification(Long appealId, String projectName, String nodeLabel, 
            String appealStatus, Long appealerId) {
        try {
            Message message = new Message();
            
            Map<String, Object> data = new HashMap<>();
            data.put("type", "APPEAL_RESULT");
            data.put("timestamp", System.currentTimeMillis());
            data.put("appealId", appealId);
            data.put("projectName", projectName);
            data.put("nodeLabel", nodeLabel);
            data.put("appealStatus", appealStatus);
            
            message.setMessage(JSON.toJSONString(data));
            
            // 通知申诉人
            if (appealerId != null) {
                String userDestination = "/user/" + appealerId + "/queue/monitoring";
                messagingTemplate.convertAndSend(userDestination, message);
            }
            
            // 同时通知所有科长
            String chiefDestination = "/topic/monitoring/chiefs";
            messagingTemplate.convertAndSend(chiefDestination, message);
            
            log.info("发送申诉审批结果通知: 项目 {} 的 {} 环节申诉结果为 {}", projectName, nodeLabel, appealStatus);
        } catch (Exception e) {
            log.error("发送申诉审批结果通知失败", e);
        }
    }
}
