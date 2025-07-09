package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.util.Date;

@ApiModel(description = "添加项目DTO")
public class AddProjectsDTO {

    /**
     * 项目ID
     */
    @ApiModelProperty(value = "项目ID")
    private Long id;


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
     * 项目负责人id
     */
    @Excel(name = "项目负责人id")
    @ApiModelProperty(value = "项目负责人ID")
    private Long principalId;

    /**
     * 施工单位ID
     */
    @Excel(name = "施工单位ID")
    @ApiModelProperty(value = "施工单位ID")
    private Long contractorId;

    /**
     * 施工经理id
     */
    @Excel(name = "施工经理id")
    @ApiModelProperty(value = "施工经理ID")
    private Long conManagerId;

    /**
     * 监理单位ID
     */
    @ApiModelProperty(value = "监理单位ID")
    private Long supervisorId;

    /**
     * 监理经理id
     */
    @ApiModelProperty(value = "监理经理id")
    private Long supervisorUserId;

    /**
     * 开始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始日期", example = "2024-11-20 12:00:00")
    private Date startDate;

    @ApiModelProperty(value = "校区")
    private String schoolDistrict;

    @ApiModelProperty(value = "第二环节处理人id")
    private Long nextUserId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getPrincipalId() {
        return principalId;
    }

    public void setPrincipalId(Long principalId) {
        this.principalId = principalId;
    }

    public Long getContractorId() {
        return contractorId;
    }

    public void setContractorId(Long contractorId) {
        this.contractorId = contractorId;
    }

    public Long getConManagerId() {
        return conManagerId;
    }

    public void setConManagerId(Long conManagerId) {
        this.conManagerId = conManagerId;
    }

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public Long getSupervisorUserId() {
        return supervisorUserId;
    }

    public void setSupervisorUserId(Long supervisorUserId) {
        this.supervisorUserId = supervisorUserId;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public String getSchoolDistrict() {
        return schoolDistrict;
    }

    public void setSchoolDistrict(String schoolDistrict) {
        this.schoolDistrict = schoolDistrict;
    }

    public Long getNextUserId() {
        return nextUserId;
    }

    public void setNextUserId(Long nextUserId) {
        this.nextUserId = nextUserId;
    }
}
