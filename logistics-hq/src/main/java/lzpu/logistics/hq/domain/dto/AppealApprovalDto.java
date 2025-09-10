package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 申诉审批DTO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@ApiModel(value = "AppealApprovalDto", description = "申诉审批数据传输对象")
public class AppealApprovalDto {

    @ApiModelProperty(value = "新的计划完成时间(同意未完成环节时必填)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date newPlannedDate;

    @ApiModelProperty(value = "审批意见")
    private String approvalComment;
}
