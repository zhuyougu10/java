package lzpu.logistics.hq.sse;

import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.service.IHqTodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resources;

/**
 * SSE 后端推送前端工具类
 */
public class SseEmitterUtil {

    // 存储所有活跃的 SseEmitter，key 通常可以是客户端的唯一标记，例如用户ID
    private static final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(SseEmitterUtil.class);

    /**
     * 创建一个指定超时时间的 SseEmitter 实例，并存入 emitters 集合中
     *
     * @param id      客户端的唯一标识
     * @param timeout 超时时间，单位毫秒，0 表示永不过期
     */
    public static SseEmitter createEmitter(String id, long timeout) {
        SseEmitter emitter = new SseEmitter(timeout);
        logger.info("客户端已连接: {}", id);
        // 添加完成和超时的回调，完成后从集合中移除该 emitter
        emitter.onCompletion(() -> emitters.remove(id));
        emitter.onTimeout(() -> {
            emitter.complete();
            emitters.remove(id);
        });
        emitters.put(id, emitter);
        return emitter;
    }


    /**
     * 向指定 id 的 SseEmitter 发送事件
     *
     * @param id    客户端的唯一标识
     * @param event 要推送的事件，可为字符串、对象等
     */
    public static void sendEvent(String id, Object event) {
        SseEmitter emitter = emitters.get(id);
        if (emitter != null) {
            try {
                emitter.send(event);
            } catch (IOException e) {
                // 推送失败处理：发起错误并移除此 emitter
                emitter.completeWithError(e);
                emitters.remove(id);
            }
        }
    }


    /**
     * 向所有的 SseEmitter 广播事件
     *
     * @param event 要推送的事件
     */
    public static void sendEventToAll(Object event) {
        emitters.forEach((id, emitter) -> {
            try {
                emitter.send(event);
            } catch (IOException e) {
                // 推送失败处理：发起错误并移除此 emitter
                emitter.completeWithError(e);
                emitters.remove(id);
            }
        });
    }

    public static void sendDataEvent(String clientId, String key, Object data) {
        HashMap<String, Object> eventData = new HashMap<>();
        eventData.put(key, data);
        SseEmitterUtil.sendEvent(clientId, eventData);
    }

    /**
     * 手动移除指定 id 的 SseEmitter
     *
     * @param id 客户端的唯一标识
     */
    public static void removeEmitter(String id) {
        SseEmitter emitter = emitters.get(id);
        if (emitter != null) {
            emitter.complete();
            emitters.remove(id);
        }
    }

}
