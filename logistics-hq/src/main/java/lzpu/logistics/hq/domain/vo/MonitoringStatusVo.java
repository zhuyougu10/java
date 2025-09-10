package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 监控状态VO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "MonitoringStatusVo", description = "监控状态视图对象")
public class MonitoringStatusVo {

    @ApiModelProperty(value = "环节步骤值", required = true, example = "1")
    private Integer stepValue;

    @ApiModelProperty(value = "监控状态", required = true,
            notes = "onTimeComplete-按时完成, timeoutComplete-超时完成, overdue-逾期未完成, inProgress-进行中, notStarted-未开始")
    private String status;

    @ApiModelProperty(value = "超时次数", required = true, example = "0")
    private Integer overtimeCount;
}