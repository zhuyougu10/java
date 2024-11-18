package lzpu.logistics.hq.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "IndexListVo", description = "项目列表视图对象")
public class IndexListVo extends BaseEntity {
    private static final long serialVersionUID = 1L;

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
    @ApiModelProperty(value = "项目类型: 1-一般项目, 2-紧急项目，3-逾期项目")
    private Long pjtType;

    /** 开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始日期")
    private Date startDate;

    /** 预计结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "预计结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "预计结束日期")
    private Date expectedEndDate;

    /** 实际结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实际结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "实际结束日期")
    private Date actualEndDate;

    /** 项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-待验收, 6-已验收, 7-结算送审, 8-审结 */
    @Excel(name = "项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-待验收, 6-已验收, 7-结算送审, 8-审结")
    @ApiModelProperty(value = "项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-待验收, 6-已验收, 7-结算送审, 8-审结")
    private Long status;

    /** 项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期 */
    @Excel(name = "项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期")
    @ApiModelProperty(value = "项目完成状态: 1-正在进行, 2-按时完成, 3-超时完成, 4-逾期")
    private Long completionStatus;

    /** 是否打包项目 0-否，1-是 */
    @Excel(name = "是否打包项目 0-否，1-是")
    @ApiModelProperty(value = "是否打包项目 0-否，1-是")
    private Integer isPkgPjt;
}
