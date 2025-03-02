package lzpu.logistics.hq.websocket.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * WebSocket消息实体类
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Message {
    /**
     * 消息发送方标识
     * 用于存储消息来源的唯一标识符（如：用户ID、设备地址等）
     */
    private String from;

    /**
     * 消息接收方标识
     * 用于存储消息目标的唯一标识符（如：用户ID、设备地址等）
     */
    private String to;

    /**
     * 消息主体内容
     * 支持存储多种格式的消息内容（如：文本/JSON/二进制数据等）
     */
    private Object message;

    /**
     * 消息时间戳
     * 记录消息生成或发送的精确时间（含日期和时间信息）
     */
    private Date time;

}

