package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 监控设置DTO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@ApiModel(value = "MonitoringSettingsDto", description = "监控设置数据传输对象")
public class MonitoringSettingsDto {

    @ApiModelProperty(value = "节点标识", required = true, example = "budgetPreparation")
    @NotBlank(message = "节点标识不能为空")
    private String nodeKey;

    @ApiModelProperty(value = "计划完成时间", required = true)
    @NotNull(message = "计划完成时间不能为空")
    private Date plannedDate;

    @ApiModelProperty(value = "合同审查计划时间(仅合同会签节点)")
    private Date reviewPlannedDate;

    @ApiModelProperty(value = "合同签订计划时间(仅合同会签节点)")
    private Date signPlannedDate;

    @ApiModelProperty(value = "验收申请计划时间(仅验收节点)")
    private Date applicationPlannedDate;

    @ApiModelProperty(value = "材料审核计划时间(仅验收节点)")
    private Date materialAuditPlannedDate;
}
