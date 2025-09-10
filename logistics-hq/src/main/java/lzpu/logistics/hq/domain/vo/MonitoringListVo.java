package lzpu.logistics.hq.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 监控列表VO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "MonitoringListVo", description = "监控列表视图对象")
public class MonitoringListVo {

    @ApiModelProperty(value = "监控项ID", required = true)
    private Long id;

    @ApiModelProperty(value = "项目名称", required = true)
    private String projectName;

    @ApiModelProperty(value = "节点名称", required = true)
    private String nodeLabel;

    @ApiModelProperty(value = "计划完成时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date plannedDate;

    @ApiModelProperty(value = "剩余天数", required = true, notes = "负数表示超时")
    private Integer remainingDays;

    @ApiModelProperty(value = "超时天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "申诉结果", notes = "null-无申诉, pending-待审批, approved-审批通过, rejected-已驳回")
    private String appealResult;

    @ApiModelProperty(value = "是否可申诉", required = true)
    private Boolean canAppeal;

    @ApiModelProperty(value = "当前申诉ID")
    private String appealId;

    @ApiModelProperty(value = "申诉理由")
    private String appealReason;

    @ApiModelProperty(value = "是否已完成", required = true)
    private Boolean isCompleted;

    @ApiModelProperty(value = "项目编号")
    private String projectNumber;

    @ApiModelProperty(value = "监控状态")
    private String monitoringStatus;
}
