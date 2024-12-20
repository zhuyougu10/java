package lzpu.logistics.hq.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 财务支付对象 hq_fin_pay
 *
 * @author lgt
 * @date 2024-12-19
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "财务支付对象 hq_fin_pay")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqFinPayMapper.HqFinPayResult")
public class HqFinPay extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 请款ID
     */
    @Excel(name = "请款ID")
    @ApiModelProperty(value = "请款ID")
    private Long reqId;

    /**
     * 提交财务系统时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "提交财务系统时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "提交财务系统时间")
    private Date sysTime;

    /**
     * 财务提交财政时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "财务提交财政时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "财务提交财政时间")
    private Date treasuryTime;

    /**
     * 财政支付状态（0未支付1已支付）
     */
    @Excel(name = "财政支付状态", readConverterExp = "0=未支付1已支付")
    @ApiModelProperty(value = "财政支付状态(0未支付1已支付)")
    private Long status;

    /**
     * 支付金额
     */
    @Excel(name = "支付金额")
    @ApiModelProperty(value = "支付金额")
    private BigDecimal payAmt;

    /**
     * 支付时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "支付时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "支付时间")
    private Date payTime;

    /**
     * 支付凭证
     */
    @Excel(name = "支付凭证")
    @ApiModelProperty(value = "支付凭证")
    private String voucher;


}
