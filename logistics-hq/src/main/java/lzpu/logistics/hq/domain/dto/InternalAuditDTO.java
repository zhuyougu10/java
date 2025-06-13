package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@ApiModel(description = "内审提交数据传输对象")
public class InternalAuditDTO {

    @NotBlank(message = "项目编号不能为空")
    @ApiModelProperty(value = "项目编号", required = true)
    private String pjtNumber;

    @NotBlank(message = "审结结果附件不能为空")
    @ApiModelProperty(value = "审结结果附件URL", required = true)
    private String internalAuditFile;

    @NotNull(message = "审结金额不能为空")
    @ApiModelProperty(value = "审结金额", required = true)
    private BigDecimal finalAuditedAmount;

    @NotNull(message = "核减率不能为空")
    @ApiModelProperty(value = "核减率(%)", required = true)
    private BigDecimal reductionRate;
} 