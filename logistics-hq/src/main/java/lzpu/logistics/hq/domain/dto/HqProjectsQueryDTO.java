package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

@Data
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
}
