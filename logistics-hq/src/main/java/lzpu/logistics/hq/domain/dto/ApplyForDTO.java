package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;

@Data
@ApiModel("申请请款DTO")
public class ApplyForDTO {
    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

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
    /**
     * 项目流程
     */
    @Excel(name = "项目流程", readConverterExp = "1=材料审核2校内支付流程3接收纸质材料4提交财务支付")
    @ApiModelProperty(value = "项目流程(跟projects的status一样)")
    private Long process;
    /**
     * 请款理由
     */
    @ApiModelProperty(value = "请款理由")
    private String reason;
}
