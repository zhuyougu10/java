package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

@ApiModel(description = "项目查询条件DTO")
public class HqProjectsQueryDTO {
    @ApiModelProperty(value = "校区", example = "官塘校区")
    private String schoolDistrict;

    @ApiModelProperty(value = "项目编号", example = "PJT001")
    private String pjtNumber; // 项目编号

    @ApiModelProperty(value = "项目名称", example = "物流项目A")
    private String name; // 项目名称

    @ApiModelProperty(value = "项目类型", example = "1")
    private Long pjtType; // 项目类型

    @ApiModelProperty(value = "开始日期", example = "2023-01-01")
    private Date startDate; // 开始日期

    @ApiModelProperty(value = "预计结束日期", example = "2023-12-31")
    private Date expectedEndDate; // 预计结束日期

    @ApiModelProperty(value = "实际结束日期", example = "2023-12-31")
    private Date actualEndDate; // 实际结束日期

    @ApiModelProperty(value = "项目状态", example = "1")
    private Long status; // 项目状态

    @ApiModelProperty(value = "施工方经理名字", example = "张三")
    private String contractorName;

    @ApiModelProperty(value = "项目负责人名字", example = "李四")
    private String principalName;

    @ApiModelProperty(value = "施工方id", example = "12345")
    private Long contractorId;

    @ApiModelProperty(value = "监理ID", example = "67890")
    private Long supervisorId;

    @ApiModelProperty(value = "预算", example = "1000000.00")
    private BigDecimal budget;

    @ApiModelProperty(value = "父项目ID")
    private Long fatherPjtId;

    @ApiModelProperty(value = "是否打包项目 0-否，1-是")
    private Long isPkgPjt;

    @ApiModelProperty(value = "提交状态 1未提交 2已提交 不传参时为全部", example = "1")
    private Long submissionStatus;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "父项目ID是否为空")
    private Boolean parentIdIsNull;

    @ApiModelProperty(value = "项目状态大于等于")
    private Long statusGte;

    public String getSchoolDistrict() {
        return schoolDistrict;
    }

    public void setSchoolDistrict(String schoolDistrict) {
        this.schoolDistrict = schoolDistrict;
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

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public Long getFatherPjtId() {
        return fatherPjtId;
    }

    public void setFatherPjtId(Long fatherPjtId) {
        this.fatherPjtId = fatherPjtId;
    }

    public Long getIsPkgPjt() {
        return isPkgPjt;
    }

    public void setIsPkgPjt(Long isPkgPjt) {
        this.isPkgPjt = isPkgPjt;
    }

    public Long getSubmissionStatus() {
        return submissionStatus;
    }

    public void setSubmissionStatus(Long submissionStatus) {
        this.submissionStatus = submissionStatus;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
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
}
