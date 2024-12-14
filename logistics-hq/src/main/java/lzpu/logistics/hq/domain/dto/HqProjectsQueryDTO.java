package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "项目查询条件DTO")
public class HqProjectsQueryDTO extends BaseEntity {
    @ApiModelProperty(value = "校区", example = "官塘校区")
    private String schoolDistrict;

    @ApiModelProperty(value = "项目编号", example = "PJT001")
    private String pjtNumber; // 项目编号

    @ApiModelProperty(value = "项目名称", example = "物流项目A")
    private String name; // 项目名称

    @ApiModelProperty(value = "项目类型", example = "1")
    private Long pjtType; // 项目类型

    @ApiModelProperty(value = "开始日期", example = "2023-01-01")
    private java.util.Date startDate; // 开始日期

    @ApiModelProperty(value = "预计结束日期", example = "2023-12-31")
    private java.util.Date expectedEndDate; // 预计结束日期

    @ApiModelProperty(value = "实际结束日期", example = "2023-12-31")
    private java.util.Date actualEndDate; // 实际结束日期

    @ApiModelProperty(value = "项目状态", example = "1")
    private Long status; // 项目状态

    @ApiModelProperty(value = "合同名称", example = "合同A")
    private String contractName; // 合同名称

    @ApiModelProperty(value = "施工方id", example = "12345")
    private Long contractorId;

    @ApiModelProperty(value = "监理ID", example = "67890")
    private Long supervisorId;

    @ApiModelProperty(value = "预算", example = "1000000.00")
    private BigDecimal budget;

    @ApiModelProperty(value = "提交状态 1未提交 2已提交 不传参时为全部", example = "1")
    private Long submissionStatus;

}
