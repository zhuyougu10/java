package lzpu.logistics.hq.utils;

import java.time.ZoneOffset;

/**
 * 系统通用常量类
 */
public class Constants {
    /**
     * WebSocket消息队列相关常量
     */
    public static final String QUEUE_NOTIFY = "/queue/notify";
    public static final String QUEUE_TODO = "/queue/todo";
    public static final String QUEUE_WECHAT = "/queue/wechat";
    public static final String QUEUE_ACCEPTANCE = "/queue/acceptance";
    public static final String TOPIC_BROADCAST = "/topic/broadcast";


    /**
     * 系统通知相关常量
     */
    public static final String SYSTEM = "system";
    public static final String ALL = "all";

    /**
     * 待办事项相关常量
     */
    public static final String TODO_COUNT = "todo_count";
    public static final String TODO_REMINDER = "todo_reminder";

    /**
     * 微信通知结果状态常量
     */
    public static final String WECHAT_OK = "wechat_ok";
    public static final String WECHAT_FAIL = "wechat_fail";
    public static final String DEFAULT_RESPONSE = "success";

    /**
     * 请求消息类型：文本
     */
    public static final String REQ_MESSAGE_TYPE_TEXT = "text";

    /**
     * 请求消息类型：图片
     */
    public static final String REQ_MESSAGE_TYPE_IMAGE = "image";

    /**
     * 请求消息类型：语音
     */
    public static final String REQ_MESSAGE_TYPE_VOICE = "voice";

    /**
     * 请求消息类型：视频
     */
    public static final String REQ_MESSAGE_TYPE_VIDEO = "video";

    /**
     * 请求消息类型：小视频
     */
    public static final String REQ_MESSAGE_TYPE_SHORTVIDEO = "shortvideo";

    /**
     * 请求消息类型：地理位置
     */
    public static final String REQ_MESSAGE_TYPE_LOCATION = "location";

    /**
     * 请求消息类型：链接
     */
    public static final String REQ_MESSAGE_TYPE_LINK = "link";


    /**
     * 请求消息类型：推送
     */
    public static final String REQ_MESSAGE_TYPE_EVENT = "event";

    /**
     * 事件类型：subscribe(订阅)
     */
    public static final String EVENT_TYPE_SUBSCRIBE = "subscribe";

    /**
     * 事件类型：unsubscribe(取消订阅)
     */
    public static final String EVENT_TYPE_UNSUBSCRIBE = "unsubscribe";

    /**
     * 事件类型：CLICK(自定义菜单点击事件)
     */
    public static final String EVENT_TYPE_CLICK = "CLICK";

    /**
     * 事件类型：VIEW(扫描二维码事件)
     */
    public static final String EVENT_TYPE_SCAN = "SCAN";

    /**
     * 事件类型：LOCATION(位置上报事件)
     */
    public static final String EVENT_TYPE_LOCATION = "LOCATION";

    /**
     * 事件类型：VIEW(自定义菜单View事件)
     */
    public static final String EVENT_TYPE_VIEW = "VIEW";

    public static final String WECHAT_REDIRECT_URL = "https://baidu.com"; // 消息跳转链接

    public static final String CHINESE_DATETIME_PATTERN = "yyyy年MM月dd日 HH时mm分ss秒";

    public static final String BASE_URL = "http://zhuyougu.cn:13000";

    public static final String MENU_OPEN_PUSH = "WX_MENU_OPEN_PUSH";
    public static final String MENU_CLOSE_PUSH = "WX_MENU_CLOSE_PUSH";
    // 消息类型
    public static final String MSG_TYPE_EVENT = "event";

    public static final ZoneOffset ZONE_OFFSET = ZoneOffset.of("+8");

    public static final String TEMPLATE_TODO_ID = "fgU8kaDpDPPx0CNnNSyNjGJtRosxWGHGRkTH7cPlc70";

    public static final String TEMPLATE_ACCEPTANCE_ID = "kvfnGDoXD4fK7cwzItlI8zojPC3kOXFLjQ2cpDxnHn4";

}
