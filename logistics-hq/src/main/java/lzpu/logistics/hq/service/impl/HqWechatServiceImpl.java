package lzpu.logistics.hq.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import lombok.extern.log4j.Log4j2;
import lzpu.logistics.common.core.domain.entity.SysUser;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.StringUtils;
import lzpu.logistics.hq.domain.HqWechat;
import lzpu.logistics.hq.mapper.HqWechatMapper;
import lzpu.logistics.hq.service.IHqWechatService;
import lzpu.logistics.hq.utils.Constants;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.utils.XmlUtil;
import lzpu.logistics.system.service.ISysUserService;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 微信服务实现类
 * 功能：处理微信消息、AccessToken管理、二维码生成、消息推送等
 *
 * @author lgt
 * @date 2025-02-11
 */
@Service
@Log4j2
public class HqWechatServiceImpl extends ServiceImpl<HqWechatMapper, HqWechat> implements IHqWechatService {
    // region 依赖注入
    @Autowired
    private HqWechatMapper hqWechatMapper;
    @Autowired
    private WxMpProperties properties;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private RestTemplate restTemplate;
    @Autowired
    private ISysUserService sysUserService;
    // endregion

    // region 常量定义
    private static final String ACCESS_TOKEN_KEY = "wx_access_token";
    private static final String TOKEN_URL_TEMPLATE = "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s";
    private static final String QR_CODE_API_TEMPLATE = "https://api.weixin.qq.com/cgi-bin/qrcode/create?access_token=%s";
    private static final String QR_REQUEST_BODY_TEMPLATE = "{\"expire_seconds\": 300, \"action_name\": \"QR_STR_SCENE\", \"action_info\": {\"scene\": {\"scene_str\": \"%s\"}}}";
    private static final String TICKET_KEY = "ticket";
    private static final String URL_KEY = "url";

    // region 常量定义（新增防重配置）
    private static final String CLICK_LOCK_KEY = "wx_click:%s:%s"; // 格式：wx_click:openId:eventKey
    private static final Integer CLICK_LOCK_TIME = 60; // 锁定60秒
    // endregion
    // endregion
    // 配置参数读取
    @Value("${wx.auto-menu.enabled:true}")
    private Boolean autoMenuEnabled;

    @Value("${wx.auto-menu.max-retries:3}")
    private Integer maxRetries;

    @Value("${wx.auto-menu.check-exists:true}")
    private Boolean checkMenuExists;

    // region 微信消息处理
    // -------------------------- 消息验证与处理 --------------------------
    @Override
    public String handleMessage(String signature, String timestamp, String nonce, String echostr) {
        String token = properties.getToken();
        String[] arr = {token, timestamp, nonce};
        Arrays.sort(arr);

        String calculatedSignature = DigestUtils.sha1Hex(String.join("", arr));
        return calculatedSignature.equals(signature) ? echostr : "Invalid request";
    }

    @Override
    public String handleMessage(HttpServletRequest request) {
        try (InputStream inputStream = request.getInputStream()) {
            Map<String, Object> xmlMap = XmlUtil.parseXML(inputStream);
            String openId = (String) xmlMap.get("FromUserName");
            String eventType = (String) xmlMap.get("Event");
            String fromUser = (String) xmlMap.get("ToUserName");
            logEventDetails(xmlMap, openId, eventType);  // 事件日志记录

            String s = processEventType(openId, xmlMap.get("EventKey"), eventType, fromUser);
            log.debug("微信消息处理结果: {}", s);
            return s;
        } catch (IOException e) {
            log.error("微信消息处理异常: {}", e.getMessage());
            return Constants.DEFAULT_RESPONSE;
        }
    }

    /**
     * 根据事件类型分发处理逻辑
     */
    private String processEventType(String openId, Object eventKey, String eventType, String fromUser) {
        if (Constants.EVENT_TYPE_UNSUBSCRIBE.equals(eventType)) {
            return handleUnbind(openId);
        } else if (Constants.EVENT_TYPE_CLICK.equals(eventType)) {
            return handleMenuClick(openId, (String) eventKey, fromUser); // 新增 CLICK 事件处理
        }
        return handleBinding(openId, (String) eventKey, fromUser);
    }


    private String handleMenuClick(String openId, String eventKey, String fromUser) {
        // region 防重复点击校验
        String lockKey = String.format(CLICK_LOCK_KEY, openId, eventKey);
        if (redisCache.getCacheObject(lockKey) != null) {
            log.warn("操作过于频繁 - OpenID: {} EventKey: {}", openId, eventKey);
            return buildTextMessage(openId, fromUser, "操作过于频繁，请稍后再试");
        }
        // endregion

        LambdaQueryWrapper<HqWechat> queryWrapper = new LambdaQueryWrapper<HqWechat>()
                .eq(HqWechat::getOpenId, openId);
        HqWechat wechat = getOne(queryWrapper);
        if (wechat == null) {
            return buildTextMessage(openId, fromUser, "请先绑定账号");
        }

        try {
            String responseMsg;
            switch (eventKey) {
                case Constants.MENU_OPEN_PUSH:
                    wechat.setPushStatus(1);
                    responseMsg = "推送已开启";
                    break;
                case Constants.MENU_CLOSE_PUSH:
                    wechat.setPushStatus(0);
                    responseMsg = "推送已关闭";
                    break;
                default:
                    responseMsg = "未知操作";
                    return buildTextMessage(openId, fromUser, responseMsg);
            }

            updateById(wechat);
            notifyUser(wechat.getUserId(), responseMsg);

            // 设置操作锁
            redisCache.setCacheObject(lockKey, "1", CLICK_LOCK_TIME, TimeUnit.SECONDS);

            return buildTextMessage(openId, fromUser, responseMsg);
        } catch (Exception e) {
            log.error("菜单点击处理异常 - OpenID: {} EventKey: {}", openId, eventKey, e);
            return buildTextMessage(openId, fromUser, "系统繁忙，请稍后重试");
        }
    }


    /**
     * 处理取消关注事件
     */
    private String handleUnbind(String openId) {
        LambdaQueryWrapper<HqWechat> queryWrapper = new LambdaQueryWrapper<HqWechat>()
                .eq(HqWechat::getOpenId, openId);
        HqWechat wechat = getOne(queryWrapper);
        if (wechat != null) {
            remove(queryWrapper);
            notifyUser(wechat.getUserId(), "微信已解绑");
        }
        return Constants.DEFAULT_RESPONSE;
    }

    /**
     * 处理用户绑定逻辑
     */
    private String handleBinding(String openId, String rawUserId, String fromUser) {
        if (StringUtils.isBlank(rawUserId)) return Constants.DEFAULT_RESPONSE;
        String userId = extractUserId(rawUserId);
        if (checkExistingBinding(userId)) {
            return Constants.DEFAULT_RESPONSE;
        }
        return createUserBinding(openId, userId, fromUser);
    }

    /**
     * 从原始事件参数中提取用户ID
     */
    private String extractUserId(String raw) {
        return raw.replaceAll("qrscene_", "").replaceAll("\\D+", "");
    }
    // endregion

    // region 用户绑定管理
    // -------------------------- 绑定状态管理 --------------------------
    private boolean checkExistingBinding(String userId) {
        HqWechat existing = getById(userId);
        if (existing != null) {
            notifyUser(userId, "微信已绑定");
            return true;
        }
        return false;
    }

    private String createUserBinding(String openId, String userId, String fromUser) {
        SysUser user = sysUserService.selectUserById(Long.valueOf(userId));
        save(new HqWechat(openId, userId));
        notifyUser(userId, "✅ 微信绑定成功，请前往公众号启用消息通知");
        String content = String.format(
                "🎉 绑定成功！%s，欢迎您！\n\n" +
                        "🔔 通知推送功能默认处于关闭状态\n" +
                        "👉 请点击底部菜单栏【开启推送】按钮启用消息通知",
                user.getNickName()
        );
        return buildTextMessage(openId, fromUser, content);
    }


    /**
     * 统一用户通知方法
     */
    private void notifyUser(String userId, String message) {
        MsgUtil.sendPrivateMessage(userId, Constants.QUEUE_WECHAT, Constants.WECHAT_OK, message);
    }
    // endregion

    // region AccessToken管理
    // -------------------------- Token生命周期管理 --------------------------
    @Override
    public String getAccessToken() {
        try {
            String cachedToken = redisCache.getCacheObject(ACCESS_TOKEN_KEY);
            if (StringUtils.isNotBlank(cachedToken)) return cachedToken;

            ResponseEntity<String> response = restTemplate.getForEntity(
                    String.format(TOKEN_URL_TEMPLATE, properties.getAppId(), properties.getSecret()),
                    String.class
            );

            return processTokenResponse(response);
        } catch (Exception e) {
            log.error("AccessToken获取失败: {}", e.getMessage());
            throw new RuntimeException("微信服务不可用", e);
        }
    }

    /**
     * 处理微信Token响应
     */
    private String processTokenResponse(ResponseEntity<String> response) {
        if (response.getStatusCode() != HttpStatus.OK || !response.hasBody()) {
            throw new RuntimeException("微信接口响应异常");
        }

        JSONObject json = JSON.parseObject(response.getBody());
        if (json.containsKey("errcode")) {
            throw new RuntimeException("微信接口错误: " + json.getString("errmsg"));
        }

        String token = json.getString("access_token");
        int expiresIn = json.getIntValue("expires_in");
        redisCache.setCacheObject(ACCESS_TOKEN_KEY, token, expiresIn - 60, TimeUnit.SECONDS);
        return token;
    }
    // endregion

    // region 二维码服务
    // -------------------------- 二维码生成逻辑 --------------------------
    @Override
    public Map<String, Object> getQrCode() {
        try {
            String requestBody = String.format(QR_REQUEST_BODY_TEMPLATE, SecurityUtils.getUserId());
            ResponseEntity<String> response = restTemplate.postForEntity(
                    String.format(QR_CODE_API_TEMPLATE, getAccessToken()),
                    requestBody,
                    String.class
            );

            return processQrResponse(response);
        } catch (Exception e) {
            log.error("二维码生成失败: {}", e.getMessage());
            throw new RuntimeException("服务暂不可用", e);
        }
    }

    /**
     * 处理二维码响应
     */
    private Map<String, Object> processQrResponse(ResponseEntity<String> response) {
        JSONObject json = JSON.parseObject(response.getBody());
        if (json == null || json.containsKey("errcode")) {
            throw new RuntimeException("二维码生成失败: " + json.getString("errmsg"));
        }

        Map<String, Object> result = new HashMap<>();
        result.put(URL_KEY, json.getString(URL_KEY));
        result.put(TICKET_KEY, json.getString(TICKET_KEY));
        log.info("二维码生成成功 - Ticket: {}", result.get(TICKET_KEY));
        return result;
    }
    // endregion

    // region 消息推送服务
    // -------------------------- 模板消息推送 --------------------------
    @Override
    public void pushMessage(String openId, String templateId, String url, Map<String, String> content) {
        try {
            JSONObject requestBody = buildTemplateMessage(openId, templateId, url, content);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    String.format("https://api.weixin.qq.com/cgi-bin/message/template/send?access_token=%s", getAccessToken()),
                    requestBody,
                    String.class
            );

            validatePushResponse(response);
        } catch (Exception e) {
            log.error("消息推送失败 - OpenID: {} 内容: {}", openId, content, e);
            throw new RuntimeException("消息推送服务异常", e);
        }
    }

    /**
     * 构建模板消息结构
     */
    private JSONObject buildTemplateMessage(String openId, String templateId, String url, Map<String, String> content) {
        JSONObject data = new JSONObject();
        content.forEach((k, v) -> data.put(k, new JSONObject()
                .fluentPut("value", v)
                .fluentPut("color", "#173177"))
        );

        return new JSONObject()
                .fluentPut("touser", openId)
                .fluentPut("template_id", templateId)
                .fluentPut("url", url)
                .fluentPut("data", data);
    }

    private String buildTextMessage(String openId, String fromUser, String content) {
        String xml = "<xml>\n" +
                "<ToUserName><![CDATA[%s]]></ToUserName>\n" +
                "<FromUserName><![CDATA[%s]]></FromUserName>\n" +
                "<CreateTime>%d</CreateTime>\n" +
                "<MsgType><![CDATA[text]]></MsgType>\n" +
                "<Content><![CDATA[%s]]></Content>\n" +
                "</xml>\n";
        return String.format(xml, openId,
                fromUser,
                new Date().getTime(),
                content);
    }

    /**
     * 验证推送响应结果
     */
    private void validatePushResponse(ResponseEntity<String> response) {
        JSONObject result = JSON.parseObject(response.getBody());
        if (result != null && result.getInteger("errcode") != 0) {
            throw new RuntimeException("推送失败: " + result.getString("errmsg"));
        }
        if (result != null) {
            log.info("消息推送成功 - 消息ID: {}", result.get("msgid"));
        }
    }
    // endregion

    // region 辅助方法
    // -------------------------- 日志与工具方法 --------------------------

    /**
     * 记录微信事件日志
     */
    private void logEventDetails(Map<String, Object> xmlMap, String openId, String eventType) {
        log.info("微信事件日志 - 用户[{}] 事件类型[{}] 完整参数: {}",
                openId,
                eventType,
                xmlMap.toString().replaceAll("\n", ""));
    }
    // endregion

    @PostConstruct
    public void initWechatMenu() {
        if (!autoMenuEnabled) {
            log.info("微信菜单自动创建功能已禁用");
            return;
        }

        try {
            log.info("开始自动创建微信菜单...");
            if (checkMenuExists && isMenuAlreadyCreated()) {
                log.info("检测到已有菜单，跳过自动创建");
                return;
            }

            createWechatMenu();
            log.info("微信菜单自动创建成功");
        } catch (Exception e) {
            log.error("微信菜单自动创建失败，开始重试... 原因: {}", e.getMessage());
            retryMenuCreation(1); // 初始化重试计数器
        }
    }

    // 校验菜单是否已存在
    private boolean isMenuAlreadyCreated() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    String.format("https://api.weixin.qq.com/cgi-bin/get_current_selfmenu_info?access_token=%s", getAccessToken()),
                    String.class
            );
            JSONObject result = JSON.parseObject(response.getBody());
            return result.containsKey("menu") && !result.getJSONObject("menu").isEmpty();
        } catch (Exception e) {
            log.warn("菜单存在性校验失败，继续执行创建逻辑。错误: {}", e.getMessage());
            return false;
        }
    }

    // 创建菜单核心逻辑
    private void createWechatMenu() {
        JSONObject menu = new JSONObject()
                .fluentPut("button", Arrays.asList(
                        new JSONObject()
                                .fluentPut("type", "click")
                                .fluentPut("name", "开启推送")
                                .fluentPut("key", Constants.MENU_OPEN_PUSH),
                        new JSONObject()
                                .fluentPut("type", "click")
                                .fluentPut("name", "关闭推送")
                                .fluentPut("key", Constants.MENU_CLOSE_PUSH)
                ));

        ResponseEntity<String> response = restTemplate.postForEntity(
                String.format("https://api.weixin.qq.com/cgi-bin/menu/create?access_token=%s", getAccessToken()),
                menu,
                String.class
        );

        JSONObject result = JSON.parseObject(response.getBody());
        if (result.getInteger("errcode") != 0) {
            throw new RuntimeException("微信接口错误: " + result.getString("errmsg"));
        }
    }

    // 指数退避重试机制
    private void retryMenuCreation(int retryCount) {
        if (retryCount > maxRetries) {
            log.error("微信菜单自动创建失败，已达最大重试次数: {}", maxRetries);
            return;
        }

        try {
            long delay = (long) Math.pow(2, retryCount) * 1000; // 2^retryCount 秒
            log.info("等待 {} 毫秒后重试...", delay);
            Thread.sleep(delay);

            createWechatMenu();
            log.info("第 {} 次重试成功", retryCount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("第 {} 次重试失败: {}", retryCount, e.getMessage());
            retryMenuCreation(retryCount + 1); // 递归调用
        }
    }
}
