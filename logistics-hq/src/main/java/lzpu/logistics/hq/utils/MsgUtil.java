package lzpu.logistics.hq.utils;

import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.hq.websocket.MessageSender;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;

@Component
public class MsgUtil {

    private static MessageSender messageSender;

    @Autowired
    private void setMessageSender(MessageSender messageSender) {
        MsgUtil.messageSender = messageSender;
    }

    private static IHqTodoService hqTodoService;

    @Autowired
    private void setHqTodoService(IHqTodoService hqTodoService) {
        MsgUtil.hqTodoService = hqTodoService;
    }

    /**
     * 发送广播消息
     *
     * @param destination 目标地址
     * @param message     消息内容
     */
    public static void sendBroadcastMessage(String destination, Message message) {
        messageSender.sendBroadcastMessage(destination, message);
    }

    /**
     * 发送广播消息
     *
     * @param message 消息内容
     */
    public static void sendBroadcastMessage(Object message) {
        messageSender.sendBroadcastMessage(Constants.TOPIC_BROADCAST, message);
    }

    /**
     * 发送私人通知
     *
     * @param userId      用户ID
     * @param destination 目标地址
     * @param message     消息内容
     */
    public static void sendPrivateNotify(String userId, String destination, Object message) {
        messageSender.sendPrivateMessage(userId, destination, message);
    }

    /**
     * 发送私人通知
     *
     * @param userId  用户ID
     * @param message 消息内容
     */
    public static void sendPrivateNotify(String userId, Message message) {
        messageSender.sendPrivateMessage(userId, Constants.QUEUE_NOTIFY, message);
    }


    /**
     * 发送私人待办事项数量
     *
     * @param userId 用户ID
     */
    public static void sendPrivateTodoCount(String userId) {
        Long count = hqTodoService.lambdaQuery()
                .eq(HqTodo::getUserId, userId)
                .eq(HqTodo::getStatus, 0)
                .count();
        HashMap<String, Integer> map = new HashMap<>();
        map.put("todoCount", count.intValue());
        sendPrivateNotify(userId, new Message(Constants.SYSTEM, userId, map, new Date()));
    }

}
