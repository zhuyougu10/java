package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;

@Data
@ApiModel(description = "审批 DTO")
public class ApprovalDTO {
    @ApiModelProperty(value = "流程 ID", required = true)
    private Long procId;

    @ApiModelProperty(value = "是否同意 (1: 同意, 2: 不同意)", required = true)
    private Long isAgree;

    @ApiModelProperty(value = "审批描述")
    private String description;

    @ApiModelProperty(value = "下一个审核人ID 只有新建项目的时候填")
    private Long nextUserId;

    @Excel(name = "预算")
    @ApiModelProperty(value = "预算 只有施工方上传预算的时候需要填", example = "100000.00")
    private BigDecimal budget;

    @ApiModelProperty(value = "附件列表 只有施工方上传的时候需要填")
    private String attachList;
}
