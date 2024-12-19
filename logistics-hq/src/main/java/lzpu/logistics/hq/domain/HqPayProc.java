package lzpu.logistics.hq.domain;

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
 * 校内支付对象 hq_pay_proc
 *
 * @author lgt
 * @date 2024-12-19
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "校内支付对象 hq_pay_proc")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqPayProcMapper.HqPayProcResult")
public class HqPayProc extends BaseEntity {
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
     * 审批单
     */
    @Excel(name = "审批单")
    @ApiModelProperty(value = "审批单")
    private String approvalForm;

    /**
     * 纸质材料状态（0未提交1提交）
     */
    @Excel(name = "纸质材料状态", readConverterExp = "0=未提交1提交")
    @ApiModelProperty(value = "纸质材料状态")
    private Long paperStatus;


}
