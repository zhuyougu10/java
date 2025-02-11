package lzpu.logistics.hq.controller.sse;

import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.hq.utils.SseEmitterUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
public class SseController {

    @Autowired
    private IHqTodoService hqTodoService;

    /**
     * 为客户端建立 SSE 连接
     *
     * @param clientId 客户端唯一标识
     */
    @GetMapping("/connect/{clientId}")
    public SseEmitter connect(@PathVariable String clientId) {
        SseEmitter emitter = SseEmitterUtil.createEmitter(clientId, 0);
        Long count = hqTodoService.lambdaQuery()
                .eq(HqTodo::getUserId, clientId)
                .eq(HqTodo::getStatus, 0)
                .count();
        SseEmitterUtil.sendDataEvent(clientId, "todoCount", count);
        return emitter;
    }



    // 其他接口可用于向某一个客户端或全部客户端推送消息
}
