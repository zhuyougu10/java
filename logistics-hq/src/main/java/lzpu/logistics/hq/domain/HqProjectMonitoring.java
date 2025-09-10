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
 * 项目监控设置对象 hq_project_monitoring
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("hq_project_monitoring")
@ApiModel(value = "HqProjectMonitoring对象", description = "项目监控设置")
public class HqProjectMonitoring extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /** 项目ID */
    @Excel(name = "项目ID")
    @ApiModelProperty(value = "项目ID", required = true)
    private Long projectId;

    /** 监控节点类型：budgetPreparation-编制预算，preApproval-事前审批，contractSign-合同会签，construction-施工，acceptance-验收 */
    @Excel(name = "监控节点类型")
    @ApiModelProperty(value = "监控节点类型", required = true)
    private String nodeType;

    /** 节点名称 */
    @Excel(name = "节点名称")
    @ApiModelProperty(value = "节点名称")
    private String nodeLabel;

    /** 计划完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "计划完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "计划完成时间", required = true)
    private Date plannedDate;

    /** 实际完成时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "实际完成时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "实际完成时间")
    private Date actualDate;

    /** 监控状态：notStarted-未开始，inProgress-进行中，onTimeComplete-按时完成，timeoutComplete-超时完成，overdue-逾期未完成 */
    @Excel(name = "监控状态")
    @ApiModelProperty(value = "监控状态")
    private String monitoringStatus;

    /** 超时次数统计 */
    @Excel(name = "超时次数")
    @ApiModelProperty(value = "超时次数", example = "0")
    private Integer overtimeCount;

    /** 是否启用监控：0-未启用，1-已启用 */
    @Excel(name = "是否启用监控")
    @ApiModelProperty(value = "是否启用监控：0-未启用，1-已启用", example = "1")
    private Integer isEnabled;

    /** 子节点字段：合同会签和验收环节可能有多个时间点 */
    @Excel(name = "子节点类型")
    @ApiModelProperty(value = "子节点类型：reviewPlannedDate-合同审查计划时间，signPlannedDate-合同签订计划时间等")
    private String subNodeType;

    /** 备注信息 */
    @Excel(name = "备注")
    @ApiModelProperty(value = "备注信息")
    private String remark;

    /** 剩余天数(计算字段，不存数据库) */
    @TableField(exist = false)
    @ApiModelProperty(value = "剩余天数，负数表示超时")
    private Integer remainingDays;

    /** 是否可申诉(计算字段) */
    @TableField(exist = false)
    @ApiModelProperty(value = "是否可申诉")
    private Boolean canAppeal;

    /** 项目对象(关联查询) */
    @TableField(exist = false)
    @ApiModelProperty(value = "关联的项目对象")
    private HqProjects project;
}
