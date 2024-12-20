package lzpu.logistics.hq.domain;

import java.math.BigDecimal;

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
 * 审批对象 hq_approval
 *
 * @author lgt
 * @date 2024-12-19
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "审批对象 hq_approval")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqApprovalMapper.HqApprovalResult")
public class HqApproval extends BaseEntity {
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
     * 审批状态（1同意2不同意）
     */
    @Excel(name = "审批状态", readConverterExp = "1=同意2不同意")
    @ApiModelProperty(value = "审批状态(0未审核 1同意 2不同意)")
    private Long status;

    /**
     * 同意金额
     */
    @Excel(name = "同意金额")
    @ApiModelProperty(value = "同意金额")
    private BigDecimal approvedAmt;

    /**
     * 拒绝原因
     */
    @Excel(name = "拒绝原因")
    @ApiModelProperty(value = "拒绝原因")
    private String reason;


}
