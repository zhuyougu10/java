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
 * 请款对象 hq_req
 *
 * @author lgt
 * @date 2024-12-19
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "请款对象 hq_req")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqReqMapper.HqReqResult")
public class HqReq extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 项目流程
     */
    @Excel(name = "项目流程", readConverterExp = "1=材料审核2校内支付流程3接收纸质材料4提交财务支付")
    @ApiModelProperty(value = "项目流程(跟projects的status一样)")
    private Long process;

    /**
     * 已支付金额
     */
    @Excel(name = "已支付金额")
    @ApiModelProperty(value = "已支付金额")
    private BigDecimal paid;

    /**
     * 未支付金额
     */
    @Excel(name = "未支付金额")
    @ApiModelProperty(value = "未支付金额")
    private BigDecimal unpaid;

    /**
     * 支付流程状态
     */
    @ApiModelProperty(value = "支付流程状态(1材料审核,2校内支付流程,3接收纸质材料,提交财务支付)")
    private Long payStatus;

    /**
     * 请款金额
     */
    @Excel(name = "请款金额")
    @ApiModelProperty(value = "请款金额")
    private BigDecimal amount;

    /**
     * 合同依据
     */
    @Excel(name = "合同依据")
    @ApiModelProperty(value = "合同依据")
    private String contract;

    /**
     * 相关文件
     */
    @Excel(name = "相关文件")
    @ApiModelProperty(value = "相关文件")
    private String documents;


}
