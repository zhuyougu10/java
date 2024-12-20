package lzpu.logistics.hq.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

/**
 * 事前审批信息对象 hq_pre_approval_info
 *
 * @author lgt
 * @date 2024-11-26
 */
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "事前审批信息对象")
@Data
public class HqPreApprovalInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 事前审批id
     */
    @ApiModelProperty(value = "事前审批id")
    private Long preApprId;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 事前审批状态
     */
    @Excel(name = "事前审批状态")
    @ApiModelProperty(value = "事前审批状态")
    private String status;

    /**
     * 事前审批单附件url
     */
    @Excel(name = "事前审批单附件url")
    @ApiModelProperty(value = "事前审批单附件url")
    private String preApprAttach;

    /**
     * 审批流程开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审批流程开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "审批流程开始时间", example = "2024-11-26")
    private Date startTime;

    /**
     * 审批流程完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "审批流程完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "审批流程完成时间", example = "2024-11-26")
    private Date endTime;

    /**
     * 项目金额
     */
    @Excel(name = "项目金额")
    @ApiModelProperty(value = "项目金额", example = "10000")
    private BigDecimal pjtPrice;

    /**
     * 经办人id
     */
    @Excel(name = "经办人id")
    @ApiModelProperty(value = "经办人id", example = "1")
    private Long approvalUserId;

}
