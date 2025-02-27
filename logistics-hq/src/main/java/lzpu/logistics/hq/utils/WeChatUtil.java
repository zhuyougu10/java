package lzpu.logistics.hq.utils;

import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.hq.domain.HqWechat;
import lzpu.logistics.hq.service.IHqWechatService;
import lzpu.logistics.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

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

    public static void sendTemplateMessage(String openId, String templateId, String url, Map<String, String> data) {
        wechatService.pushMessage(openId, templateId, url, data);
    }

    public static void sendTodoMessage(String userId, String title, String content) {
        HqWechat wechat = wechatService.getById(userId);
        if (wechat == null || wechat.getPushStatus() == 0) {
            return;
        }
        SysUser user = userService.selectUserById(Long.parseLong(userId));
        String openId = wechat.getOpenId();
        String url = Constants.BASE_URL;
        Map<String, String> data = Map.of("name", user.getNickName(), "title", title, "content", content, "time",
                CHINESE_FORMATTER.format(LocalDateTime.now()));
        sendTemplateMessage(openId, Constants.TEMPLATE_ID, url, data);
    }
}
