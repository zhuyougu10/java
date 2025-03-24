package lzpu.logistics.hq.utils;

import lombok.extern.slf4j.Slf4j;
import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.hq.domain.HqWechat;
import lzpu.logistics.hq.service.IHqWechatService;
import lzpu.logistics.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Slf4j
@Component
public class WeChatUtil {
    private static IHqWechatService wechatService;

    @Autowired
    public void setWechatService(IHqWechatService wechatService) {
        WeChatUtil.wechatService = wechatService;
    }

    private static ISysUserService userService;

    @Autowired
    public void setUserService(ISysUserService userService) {
        WeChatUtil.userService = userService;
    }

    private static final DateTimeFormatter CHINESE_FORMATTER =
            DateTimeFormatter.ofPattern(Constants.CHINESE_DATETIME_PATTERN);

    /**
     * 发送微信模板消息给指定用户。
     *
     * @param openId     用户的唯一标识（OpenID）
     * @param templateId 模板消息的唯一标识
     * @param url        点击消息后跳转的URL，可为空
     * @param data       模板中各字段的键值对数据，键为字段名，值为具体展示内容
     */
    public static void sendTemplateMessage(String openId, String templateId, String url, Map<String, String> data) {
        wechatService.pushMessage(openId, templateId, url, data);
    }


    /**
     * 发送待办事项消息到微信
     *
     * @param userId  用户ID，用于获取微信配置和用户信息
     * @param title   待办事项标题
     * @param content 待办事项内容
     */
    public static void sendTodoMessage(String userId, String title, String content) {
        HqWechat wechat = getHqWechat(userId);

        if (wechat == null || wechat.getPushStatus() == 0) {
            return;
        }
        SysUser user = userService.selectUserById(Long.parseLong(userId));
        String openId = wechat.getOpenId();
        String url = Constants.BASE_URL;
        Map<String, String> data = Map.of("name", user.getNickName(), "title", title, "content", content, "time",
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").format(LocalDateTime.now()));
        log.info("发送模板消息到微信: {}", data);
        sendTemplateMessage(openId, Constants.TEMPLATE_TODO_ID, url, data);
    }


    public static HqWechat getHqWechat(String userId) {
        return wechatService.getById(userId);
    }


}
