package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 监控申诉对象 hq_monitoring_appeal
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("hq_monitoring_appeal")
@ApiModel(value = "HqMonitoringAppeal对象", description = "监控申诉")
public class HqMonitoringAppeal extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /** 监控项ID */
    @Excel(name = "监控项ID")
    @ApiModelProperty(value = "监控项ID", required = true)
    private Long monitoringId;

    /** 项目ID */
    @Excel(name = "项目ID")
    @ApiModelProperty(value = "项目ID", required = true)
    private Long projectId;

    /** 申诉人ID */
    @Excel(name = "申诉人ID")
    @ApiModelProperty(value = "申诉人ID", required = true)
    private Long appealerId;

    /** 申诉人姓名 */
    @Excel(name = "申诉人姓名")
    @ApiModelProperty(value = "申诉人姓名")
    private String appealerName;

    /** 申诉理由 */
    @Excel(name = "申诉理由")
    @ApiModelProperty(value = "申诉理由", required = true)
    private String reason;

    /** 原计划完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "原计划完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "原计划完成时间")
    private Date originalPlannedDate;

    /** 申诉状态：pending-待审批，approved-已同意，rejected-已驳回 */
    @Excel(name = "申诉状态")
    @ApiModelProperty(value = "申诉状态：pending-待审批，approved-已同意，rejected-已驳回")
    private String appealStatus;

    /** 审批人ID */
    @Excel(name = "审批人ID")
    @ApiModelProperty(value = "审批人ID")
    private Long approverId;

    /** 审批人姓名 */
    @Excel(name = "审批人姓名")
    @ApiModelProperty(value = "审批人姓名")
    private String approverName;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批时间")
    private Date approvalTime;

    /** 审批意见 */
    @Excel(name = "审批意见")
    @ApiModelProperty(value = "审批意见")
    private String approvalComment;

    /** 新的计划完成时间(同意申诉时设置) */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "新计划完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "新的计划完成时间")
    private Date newPlannedDate;

    /** 关联的监控对象 */
    @TableField(exist = false)
    @ApiModelProperty(value = "关联的监控对象")
    private HqProjectMonitoring monitoring;
}
