package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.HqWechat;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 微信Service接口
 *
 * @author lgt
 * @date 2025-02-11
 */
public interface IHqWechatService extends IService<HqWechat> {

    String handleMessage(String signature, String timestamp, String nonce, String echostr);

    String handleMessage(HttpServletRequest request);

    String getAccessToken();

    Map<String, Object> getQrCode();

    void pushMessage(String openId, String templateId, String url, Map<String, String> content);
}
