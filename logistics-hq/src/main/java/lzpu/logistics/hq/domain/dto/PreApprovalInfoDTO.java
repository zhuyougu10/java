package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.PositiveOrZero;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class PreApprovalInfoDTO {
    /**
     * 项目编号
     */
    @NotNull(message = "项目编号不能为空")
    @Size(min = 1, max = 50, message = "项目编号长度必须在1到50之间")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 事前审批状态
     */
    @NotNull(message = "事前审批状态不能为空")
    @Size(min = 1, max = 20, message = "事前审批状态长度必须在1到20之间")
    @Excel(name = "事前审批状态")
    @ApiModelProperty(value = "事前审批状态")
    private String status;

    /**
     * 事前审批单附件url
     */
    @NotNull(message = "审批流程开始时间不能为空")
    @ApiModelProperty(value = "事前审批单附件url")
    private String preApprAttach;

    /**
     * 项目金额
     */
    @NotNull(message = "项目金额不能为空")
    @PositiveOrZero(message = "项目金额必须大于或等于零")
    @Excel(name = "项目金额")
    @ApiModelProperty(value = "项目金额", example = "10000")
    private BigDecimal pjtPrice;

    /**
     * 审批流程开始时间
     */
    @NotNull(message = "审批流程开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批流程开始时间", example = "2024-11-26")
    private Date startTime;

    /**
     * 审批流程完成时间
     */
    @NotNull(message = "审批流程完成时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "审批流程完成时间", example = "2024-11-26")
    private Date endTime;

    /**
     * 提交状态 0-保存 1-提交 -1终止项目
     */
    @NotNull(message = "提交状态不能为空")
    @Pattern(regexp = "^(0|1|-1)$", message = "提交状态必须为0（保存）、1（提交）或-1（终止项目）")
    @ApiModelProperty(value = "提交状态 0-保存 1-提交 -1终止项目", example = "1")
    private Long submit;

    public boolean verifySubmission() {
        return submit == 1 && status.equals("已完成事前审批");
    }

}
