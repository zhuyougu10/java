package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 监控申诉DTO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@ApiModel(value = "MonitoringAppealDto", description = "监控申诉数据传输对象")
public class MonitoringAppealDto {

    @ApiModelProperty(value = "监控项ID", required = true)
    @NotNull(message = "监控项ID不能为空")
    private Long monitoredNodeId;

    @ApiModelProperty(value = "申诉理由", required = true)
    @NotBlank(message = "申诉理由不能为空")
    private String reason;
}