package lzpu.logistics.hq.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ReportVO {
    /**
     * 校区
     */
    @Excel(name = "校区")
    @ApiModelProperty(value = "校区")
    private String schoolDistrict;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 项目名称
     */
    @Excel(name = "项目名称")
    @ApiModelProperty(value = "项目名称")
    private String name;

    /**
     * 项目类型: 1-一般项目, 2-紧急项目，3-逾期项目
     */
    @Excel(name = "项目类型")
    @ApiModelProperty(value = "项目类型: 1-一般项目, 2-紧急项目")
    private String pjtType;

    /**
     * 实际成本
     */
    @Excel(name = "项目金额")
    @ApiModelProperty(value = "项目金额", example = "95000.00")
    private BigDecimal actualCost;

    @Excel(name = "项目负责人")
    @ApiModelProperty(value = "项目负责人")
    private String principal;

    @Excel(name = "施工单位")
    @ApiModelProperty(value = "施工单位")
    private String contractor;

    @Excel(name = "施工方项目经理")
    @ApiModelProperty(value = "施工方项目经理")
    private String conManager;

    @Excel(name = "施工方联系电话")
    @ApiModelProperty(value = "施工方联系电话")
    private String conManagerPhone;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "开始时间", example = "2024-11-20")
    private Date startDate;

    /**
     * 实际结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "实际完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "实际完成时间", example = "2024-12-25")
    private Date actualEndDate;

    /**
     * 项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-验收, 6-工程评价, 7-结算送审, 8-请款, -1-项目终止
     */
    @Excel(name = "项目状态")
    @ApiModelProperty(value = "项目状态: 1-编制预算, 2-事前审批, 3-合同会签, 4-施工, 5-验收, 6-评价送审与结款, -1-项目终止")
    private String status;

    /**
     * 首款
     */
    @Excel(name = "首款")
    @ApiModelProperty(value = "首款", example = "50000.00")
    private BigDecimal advancePayment;

    /**
     * 尾款
     */
    @Excel(name = "尾款")
    @ApiModelProperty(value = "尾款", example = "50000.00")
    private BigDecimal finalPayment;

    /**
     * 质保金
     */
    @Excel(name = "质保金")
    @ApiModelProperty(value = "质保金", example = "10000.00")
    private BigDecimal warrantyFee;

}
