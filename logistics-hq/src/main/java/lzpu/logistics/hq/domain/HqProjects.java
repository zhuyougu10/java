package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lzpu.logistics.hq.domain.vo.ProjectUserVo;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 项目信息对象 hq_projects
 *
 * @author lgt
 * @date 2024-11-20
 */
@Setter
@Getter
@ApiModel(description = "项目信息对象")
@AllArgsConstructor
@NoArgsConstructor
public class HqProjects extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 项目ID
     */
    @ApiModelProperty(value = "项目ID")
    private Long id;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 项目名称
     */
    @Excel(name = "项目名称")
    @ApiModelProperty(value = "项目名称")
    private String name;

    /**
     * 项目类型: 1-一般项目, 2-紧急项目，3-逾期项目
     */
    @Excel(name = "项目类型: 1-一般项目, 2-紧急项目")
    @ApiModelProperty(value = "项目类型: 1-一般项目, 2-紧急项目")
    private Long pjtType;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始日期", example = "2024-11-20 12:00:00")
    private Date startDate;

    /**
     * 预计结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "预计结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计结束日期", example = "2024-12-20 12:00:00")
    private Date expectedEndDate;

    /**
     * 实际结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "实际结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "实际结束日期", example = "2024-12-25 12:00:00")
    private Date actualEndDate;

    /**
     * 项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-验收, 6-工程评价, 7-结算送审, 8-请款, -1-项目终止
     */
    @Excel(name = "项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-待验收, 6-已验收, 7-结算送审, 8-审结")
    @ApiModelProperty(value = "项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-验收, 6-评价送审与结款, -1-项目终止")
    private Long status;

    /**
     * 合同名称
     */
    @Excel(name = "合同名称")
    @ApiModelProperty(value = "合同名称")
    private String contractName;

    /**
     * 施工单位ID
     */
    @Excel(name = "施工单位ID")
    @ApiModelProperty(value = "施工单位ID")
    private Long contractorId;

    @TableField(exist = false)
    @ApiModelProperty(value = "施工单位对象")
    private HqUnits contractor;

    /**
     * 监理单位ID
     */
    @Excel(name = "监理单位ID")
    @ApiModelProperty(value = "监理单位ID")
    private Long supervisorId;

    @TableField(exist = false)
    @ApiModelProperty(value = "监理单位对象")
    private HqUnits supervisor;

    /**
     * 预算
     */
    @Excel(name = "预算")
    @ApiModelProperty(value = "预算", example = "100000.00")
    private BigDecimal budget;

    /**
     * 实际成本
     */
    @Excel(name = "实际成本")
    @ApiModelProperty(value = "实际成本", example = "95000.00")
    private BigDecimal actualCost;

    /**
     * 创建者ID
     */
    @Excel(name = "创建者ID")
    @ApiModelProperty(value = "创建者ID")
    private Long createdBy;

    /**
     * 项目负责人id
     */
    @Excel(name = "项目负责人id")
    @ApiModelProperty(value = "项目负责人ID")
    private Long principalId;

    @TableField(exist = false)
    @ApiModelProperty(value = "项目负责人对象")
    private ProjectUserVo principal;

    /**
     * 施工经理id
     */
    @Excel(name = "施工经理id")
    @ApiModelProperty(value = "施工经理ID")
    private Long conManagerId;

    @TableField(exist = false)
    @ApiModelProperty(value = "施工经理对象")
    private ProjectUserVo conManager;

    /**
     * 施工经理电话
     */
    @Excel(name = "施工经理电话")
    @ApiModelProperty(value = "施工经理电话")
    private String conManagerPhone;

    @ApiModelProperty(value = "监理经理id")
    private Long supervisorUserId;

    @TableField(exist = false)
    @ApiModelProperty(value = "监理经理对象")
    private ProjectUserVo supervisorUser;


    /**
     * 是否打包项目 0-否，1-是
     */
    @Excel(name = "是否打包项目 0-否，1-是")
    @ApiModelProperty(value = "是否打包项目 0-否，1-是")
    private Long isPkgPjt;

    /**
     * 父项目ID
     */
    @Excel(name = "父项目ID")
    @ApiModelProperty(value = "父项目ID")
    private Long fatherPjtId;

    /**
     * 最后更新者ID
     */
    @Excel(name = "最后更新者ID")
    @ApiModelProperty(value = "最后更新者ID")
    private Long updatedBy;

    /**
     * 校区
     */
    @Excel(name = "校区")
    @ApiModelProperty(value = "校区")
    private String schoolDistrict;

    /**
     * 项目描述
     */
    @Excel(name = "项目描述")
    @ApiModelProperty(value = "项目描述")
    private String pjtDescription;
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
     * 项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期
     */
    @Excel(name = "项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期")
    @ApiModelProperty(value = "项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期")
    private Long completionStatus;

    @ApiModelProperty(value = "提交状态 1未提交 2已提交 不传参时为全部", example = "1")
    @TableField(exist = false)
    private Long submissionStatus;

    // todo 记得挪到 Vo
    @Excel(name = "下一处理人")
    @ApiModelProperty(value = "下一处理人")
    @TableField(exist = false)
    private Long nextUserId;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("pjtNumber", getPjtNumber())
                .append("name", getName())
                .append("pjtType", getPjtType())
                .append("startDate", getStartDate())
                .append("expectedEndDate", getExpectedEndDate())
                .append("actualEndDate", getActualEndDate())
                .append("status", getStatus())
                .append("contractName", getContractName())
                .append("contractorId", getContractorId())
                .append("supervisorId", getSupervisorId())
                .append("budget", getBudget())
                .append("actualCost", getActualCost())
                .append("createdBy", getCreatedBy())
                .append("principalId", getPrincipalId())
                .append("conManagerId", getConManagerId())
                .append("conManagerPhone", getConManagerPhone())
                .append("isPkgPjt", getIsPkgPjt())
                .append("fatherPjtId", getFatherPjtId())
                .append("updatedBy", getUpdatedBy())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .append("schoolDistrict", getSchoolDistrict())
                .append("pjtDescription", getPjtDescription())
                .append("completionStatus", getCompletionStatus())
                .toString();
    }
}
