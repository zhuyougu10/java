package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(description = "项目预算DTO")
public class BudgetDto {

    /** 项目ID */
    @ApiModelProperty(value = "项目ID")
    private Long id;

    /** 项目编号 */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /** 项目名称 */
    @Excel(name = "项目名称")
    @ApiModelProperty(value = "项目名称")
    private String name;

    /** 项目类型: 1-一般项目, 2-紧急项目，3-逾期项目 */
    @Excel(name = "项目类型: 1-一般项目, 2-紧急项目")
    @ApiModelProperty(value = "项目类型: 1-一般项目, 2-紧急项目, 3-逾期项目")
    private Long pjtType;

    /** 项目负责人id */
    @Excel(name = "项目负责人id")
    @ApiModelProperty(value = "项目负责人ID")
    private Long principalId;

    /** 施工单位ID */
    @Excel(name = "施工单位ID")
    @ApiModelProperty(value = "施工单位ID")
    private Long contractorId;

    /** 施工经理id */
    @Excel(name = "施工经理id")
    @ApiModelProperty(value = "施工经理ID")
    private Long conManagerId;

    /** 开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始日期", example = "2024-11-20 12:00:00")
    private Date startDate;

    /** 预算 */
    @Excel(name = "预算")
    @ApiModelProperty(value = "预算", example = "100000.00")
    private BigDecimal budget;
}
