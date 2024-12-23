package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PreApprovalInfoDTO {
    /**
     * 项目编号
     */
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
    @ApiModelProperty(value = "事前审批单附件url")
    private String preApprAttach;

    /**
     * 项目金额
     */
    @Excel(name = "项目金额")
    @ApiModelProperty(value = "项目金额", example = "10000")
    private BigDecimal pjtPrice;
    /**
     * 审批流程开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批流程开始时间", example = "2024-11-26")
    private Date startTime;

    /**
     * 审批流程完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批流程完成时间", example = "2024-11-26")
    private Date endTime;


    /**
     * 提交状态 0-保存 1-提交 -1终止项目
     */
    @ApiModelProperty(value = "提交状态 0-保存 1-提交 -1终止项目", example = "1")
    private Long submit;

    public boolean verifySubmission() {
        return submit == 1 && status.equals("已完成事前审批");
    }

}
