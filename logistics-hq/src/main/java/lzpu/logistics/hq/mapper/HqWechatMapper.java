package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqWechat;

/**
 * 微信Mapper接口
 *
 * @author lgt
 * @date 2025-02-11
 */
public interface HqWechatMapper extends BaseMapper<HqWechat> {

    int insertWeChat(HqWechat wechat);
}
