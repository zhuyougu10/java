package lzpu.logistics.hq.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import lombok.extern.log4j.Log4j2;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.utils.SseEmitterUtil;
import lzpu.logistics.hq.utils.XmlUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqWechatMapper;
import lzpu.logistics.hq.domain.HqWechat;
import lzpu.logistics.hq.service.IHqWechatService;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 微信Service业务层处理
 *
 * @author lgt
 * @date 2025-02-11
 */
@Service
@Log4j2
public class HqWechatServiceImpl extends ServiceImpl<HqWechatMapper, HqWechat> implements IHqWechatService {
    @Autowired
    private HqWechatMapper hqWechatMapper;
    @Autowired
    private WxMpProperties properties;
    @Autowired
    private RedisCache redisCache;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public String handleMessage(String signature, String timestamp, String nonce, String echostr) {
        String token = properties.getToken();
        String[] arr = {token, timestamp, nonce};
        Arrays.sort(arr);
        StringBuilder content = new StringBuilder();
        for (String s : arr) {
            content.append(s);
        }
        String tempStr = DigestUtils.sha1Hex(content.toString());
        if (tempStr.equals(signature)) {
            log.info("微信接入成功");
            return echostr;
        } else {
            log.error("微信接入失败");
            return "Invalid request";
        }
    }

    @Override
    public String handleMessage(HttpServletRequest request) {
        try {
            InputStream inputStream = request.getInputStream();
            Map<String, Object> map = XmlUtil.parseXML(inputStream);

            String userOpenId = (String) map.get("FromUserName");
            String userId = ((String) map.get("EventKey"));
            String event = (String) map.get("Event");
            if ("subscribe".equals(event)) {
                log.info("用户关注:{}", userOpenId);
            } else if ("SCAN".equals(event)) {
                log.info("用户扫码:{}", userOpenId);
            }
            log.info("接收参数:{}", map);
            if (userId != null) {
                userId = userId.contains("qrscene_") ? userId.replaceAll("\\D+", "") : userId;
                HqWechat wechat = getById(userId);
                if (wechat != null) {
                    SseEmitterUtil.sendDataEvent(userId, "bindWeChat", "绑定失败,已绑定微信");
                    return "success";
                }
                wechat = new HqWechat();
                wechat.setOpenId(userOpenId);
                wechat.setUserId(userId);
                save(wechat);
                SseEmitterUtil.sendDataEvent(userId, "bindWeChat", "绑定成功");
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return "success";
    }

    @Override
    public String getAccessToken() {
        String key = "wx_access_token";
        if (redisCache.getCacheObject(key) != null) {
            return redisCache.getCacheObject(key).toString();
        }
        String url = String.format("https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s", properties.getAppId(), properties.getSecret());
        ResponseEntity<String> result = restTemplate.getForEntity(url, String.class);
        if (result.getStatusCode() == HttpStatus.OK) {
            JSONObject jsonObject = JSON.parseObject(result.getBody());
            if (jsonObject != null) {
                String accessToken = jsonObject.getString("access_token");
                Integer expiresIn = jsonObject.getInteger("expires_in");
                redisCache.setCacheObject(key, accessToken, expiresIn, TimeUnit.SECONDS);
                return accessToken;
            }
        }
        return null;
    }

    @Override
    public Map<String, Object> getQrCode() {
        String url = String.format("https://api.weixin.qq.com/cgi-bin/qrcode/create?access_token=%s", getAccessToken());
        Long userId = SecurityUtils.getUserId();
        ResponseEntity<String> result = restTemplate.postForEntity(url, "{\"expire_seconds\": 604800, \"action_name\": \"QR_STR_SCENE\", \"action_info\": {\"scene\": {\"scene_str\": \"" + userId + "\"}}}", String.class);
        log.info("二维码:{}", result.getBody());

        JSONObject jsonObject = JSON.parseObject(result.getBody());
        Map<String, Object> map = new HashMap<>();
        if (jsonObject != null) {
            map.put("ticket", jsonObject.getString("ticket"));
            map.put("url", jsonObject.getString("url"));
        }

        return map;
    }
}
