package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.extern.log4j.Log4j2;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.annotation.PostConstruct;
import java.io.Serializable;


/**
 * 微信对象 hq_wechat
 *
 * @author lgt
 * @date 2025-02-11
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(description = "微信对象 hq_wechat")
@Log4j2
public class HqWechat implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键", required = true)
    private String openId;

    @TableId(value = "user_id", type = IdType.INPUT)
    @ApiModelProperty(value = "主键", required = true)
    private String userId;

    @ApiModelProperty(value = "推送状态 0:关闭 1:开启", required = true)
    private Integer pushStatus;

    public HqWechat(String openId) {
        this.openId = openId;
    }

    public HqWechat(String openId, String userId) {
        this.openId = openId;
        this.userId = userId;
    }


}
