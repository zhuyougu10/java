package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lzpu.logistics.hq.domain.vo.ProjectUserVo;
import lzpu.logistics.hq.domain.vo.MonitoringStatusVo;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 项目信息对象 hq_projects
 *
 * @author lgt
 * @date 2024-11-20
 */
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

    @ApiModelProperty(value = "施工方经理名字", example = "张三")
    @TableField(exist = false)
    private String contractorName;

    @ApiModelProperty(value = "项目负责人名字", example = "李四")
    @TableField(exist = false)
    private String principalName;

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
     * 合同金额
     */
    @Excel(name = "合同金额")
    @ApiModelProperty(value = "合同金额")
    private BigDecimal contractAmount;

    /**
     * 实际成本
     */
    @Excel(name = "实际金额")
    @ApiModelProperty(value = "实际金额", example = "95000.00")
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

    /**
     * 监理经理id
     */
    @Excel(name = "监理经理id")
    @ApiModelProperty(value = "监理经理id")
    private Long supervisorUserId;

    @TableField(exist = false)
    @ApiModelProperty(value = "监理经理对象")
    private ProjectUserVo supervisorUser;


    /**
     * 是否打包项目 0-普通项目, 1-可打包的独立项目, 2-总包项目(容器)
     */
    @Excel(name = "是否打包项目 0-否，1-是")
    @ApiModelProperty(value = "是否打包项目 0-普通项目, 1-可打包的独立项目, 2-总包项目(容器)")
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

    /**
     * 首款
     */
    @Excel(name = "首款")
    @ApiModelProperty(value = "首款", example = "50000.00")
    private BigDecimal advancePayment;

    /**
     * 尾款
     */
    @Excel(name = "尾款")
    @ApiModelProperty(value = "尾款", example = "50000.00")
    private BigDecimal finalPayment;

    /**
     * 质保金
     */
    @Excel(name = "质保金")
    @ApiModelProperty(value = "质保金", example = "10000.00")
    private BigDecimal warrantyFee;

    @TableField(exist = false)
    private Boolean parentIdIsNull;

    @TableField(exist = false)
    private Long statusGte;

    @TableField(exist = false)
    private Integer year;

    /**
     * 用于in查询
     */
    @TableField(exist = false)
    private List<Long> ids;

    /**
     * 用于查询最大项目编号
     */
    @TableField(exist = false)
    private String pjtNumberPrefix;

    /**
     * 子项目列表
     */
    @TableField(exist = false)
    private List<HqProjects> children;

    /**
     * 监控状态列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "监控状态列表")
    private List<MonitoringStatusVo> monitoringStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPjtNumber() {
        return pjtNumber;
    }

    public void setPjtNumber(String pjtNumber) {
        this.pjtNumber = pjtNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getPjtType() {
        return pjtType;
    }

    public void setPjtType(Long pjtType) {
        this.pjtType = pjtType;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getExpectedEndDate() {
        return expectedEndDate;
    }

    public void setExpectedEndDate(Date expectedEndDate) {
        this.expectedEndDate = expectedEndDate;
    }

    public Date getActualEndDate() {
        return actualEndDate;
    }

    public void setActualEndDate(Date actualEndDate) {
        this.actualEndDate = actualEndDate;
    }

    public Long getStatus() {
        return status;
    }

    public void setStatus(Long status) {
        this.status = status;
    }

    public String getContractName() {
        return contractName;
    }

    public void setContractName(String contractName) {
        this.contractName = contractName;
    }

    public String getContractorName() {
        return contractorName;
    }

    public void setContractorName(String contractorName) {
        this.contractorName = contractorName;
    }

    public String getPrincipalName() {
        return principalName;
    }

    public void setPrincipalName(String principalName) {
        this.principalName = principalName;
    }

    public Long getContractorId() {
        return contractorId;
    }

    public void setContractorId(Long contractorId) {
        this.contractorId = contractorId;
    }

    public HqUnits getContractor() {
        return contractor;
    }

    public void setContractor(HqUnits contractor) {
        this.contractor = contractor;
    }

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public HqUnits getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(HqUnits supervisor) {
        this.supervisor = supervisor;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public BigDecimal getContractAmount() {
        return contractAmount;
    }

    public void setContractAmount(BigDecimal contractAmount) {
        this.contractAmount = contractAmount;
    }

    public BigDecimal getActualCost() {
        return actualCost;
    }

    public void setActualCost(BigDecimal actualCost) {
        this.actualCost = actualCost;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(Long principalId) {
        this.principalId = principalId;
    }

    public ProjectUserVo getPrincipal() {
        return principal;
    }

    public void setPrincipal(ProjectUserVo principal) {
        this.principal = principal;
    }

    public Long getConManagerId() {
        return conManagerId;
    }

    public void setConManagerId(Long conManagerId) {
        this.conManagerId = conManagerId;
    }

    public ProjectUserVo getConManager() {
        return conManager;
    }

    public void setConManager(ProjectUserVo conManager) {
        this.conManager = conManager;
    }

    public String getConManagerPhone() {
        return conManagerPhone;
    }

    public void setConManagerPhone(String conManagerPhone) {
        this.conManagerPhone = conManagerPhone;
    }

    public Long getSupervisorUserId() {
        return supervisorUserId;
    }

    public void setSupervisorUserId(Long supervisorUserId) {
        this.supervisorUserId = supervisorUserId;
    }

    public ProjectUserVo getSupervisorUser() {
        return supervisorUser;
    }

    public void setSupervisorUser(ProjectUserVo supervisorUser) {
        this.supervisorUser = supervisorUser;
    }

    public Long getIsPkgPjt() {
        return isPkgPjt;
    }

    public void setIsPkgPjt(Long isPkgPjt) {
        this.isPkgPjt = isPkgPjt;
    }

    public Long getFatherPjtId() {
        return fatherPjtId;
    }

    public void setFatherPjtId(Long fatherPjtId) {
        this.fatherPjtId = fatherPjtId;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public String getSchoolDistrict() {
        return schoolDistrict;
    }

    public void setSchoolDistrict(String schoolDistrict) {
        this.schoolDistrict = schoolDistrict;
    }

    public String getPjtDescription() {
        return pjtDescription;
    }

    public void setPjtDescription(String pjtDescription) {
        this.pjtDescription = pjtDescription;
    }

    public BigDecimal getPaid() {
        return paid;
    }

    public void setPaid(BigDecimal paid) {
        this.paid = paid;
    }

    public BigDecimal getUnpaid() {
        return unpaid;
    }

    public void setUnpaid(BigDecimal unpaid) {
        this.unpaid = unpaid;
    }

    public Long getCompletionStatus() {
        return completionStatus;
    }

    public void setCompletionStatus(Long completionStatus) {
        this.completionStatus = completionStatus;
    }

    public Long getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(Long submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public Long getNextUserId() {
        return nextUserId;
    }

    public void setNextUserId(Long nextUserId) {
        this.nextUserId = nextUserId;
    }

    public BigDecimal getAdvancePayment() {
        return advancePayment;
    }

    public void setAdvancePayment(BigDecimal advancePayment) {
        this.advancePayment = advancePayment;
    }

    public BigDecimal getFinalPayment() {
        return finalPayment;
    }

    public void setFinalPayment(BigDecimal finalPayment) {
        this.finalPayment = finalPayment;
    }

    public BigDecimal getWarrantyFee() {
        return warrantyFee;
    }

    public void setWarrantyFee(BigDecimal warrantyFee) {
        this.warrantyFee = warrantyFee;
    }

    public Boolean getParentIdIsNull() {
        return parentIdIsNull;
    }

    public void setParentIdIsNull(Boolean parentIdIsNull) {
        this.parentIdIsNull = parentIdIsNull;
    }

    public Long getStatusGte() {
        return statusGte;
    }

    public void setStatusGte(Long statusGte) {
        this.statusGte = statusGte;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }

    public String getPjtNumberPrefix() {
        return pjtNumberPrefix;
    }

    public void setPjtNumberPrefix(String pjtNumberPrefix) {
        this.pjtNumberPrefix = pjtNumberPrefix;
    }

    public List<HqProjects> getChildren() {
        return children;
    }

    public void setChildren(List<HqProjects> children) {
        this.children = children;
    }

    public List<MonitoringStatusVo> getMonitoringStatus() {
        return monitoringStatus;
    }

    public void setMonitoringStatus(List<MonitoringStatusVo> monitoringStatus) {
        this.monitoringStatus = monitoringStatus;
    }
}
