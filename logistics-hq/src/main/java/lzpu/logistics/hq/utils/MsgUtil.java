package lzpu.logistics.hq.utils;

import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.hq.websocket.MessageSender;
import lzpu.logistics.hq.websocket.vo.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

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
     * 发送私信功能
     * <p>
     * 该方法用于向特定用户发送一条私信它封装了消息的创建和发送过程，
     * 将消息格式化并传递给消息发送器，以便进一步处理和发送
     *
     * @param userId  用户ID，标识消息的目标用户
     * @param from    发送者用户名，标识消息的来源
     * @param message 消息内容，包含实际的通信信息
     */
    public static void sendPrivateMessage(String userId, String destination, String from, Object message) {
        // 创建并发送私信消息
        messageSender.sendPrivateMessage(userId, destination, new Message(from, userId, message, new Date()));
    }

    /**
     * 发送公共消息到指定主题
     *
     * @param from    发送者标识
     * @param message 消息内容
     */
    public static void sendPublicMessage(String from, String message) {
        // 创建消息对象，设置发送者、接收者为所有人、消息内容和发送时间
        messageSender.sendBroadcastMessage(Constants.TOPIC_BROADCAST, new Message(from, Constants.ALL, message, new Date()));
    }

    /**
     * 发送用户的待办事项数量
     * 此方法查询指定用户ID下所有未完成（状态为0）的待办事项，并将数量发送给该用户
     *
     * @param userId 用户ID，用于查询待办事项和发送消息
     */
    public static void sendPrivateTodoCount(String userId) {
        // 查询用户未完成的待办事项数量
        Long count = hqTodoService.lambdaQuery()
                .eq(HqTodo::getUserId, userId)
                .eq(HqTodo::getStatus, 0)
                .count();
        // 发送私信给用户，内容包括待办事项的数量
        sendPrivateMessage(userId, Constants.QUEUE_TODO, Constants.TODO_COUNT, count);
    }

}
