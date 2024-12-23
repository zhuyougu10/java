package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import lzpu.logistics.hq.domain.vo.ReviewerVO;

import java.util.Date;

/**
 * 编制预算审批过程对象 hq_prep_budget_process
 *
 * @author lgt
 * @date 2024-11-23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "编制预算审批过程对象")
public class HqPrepBudgetProcess extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 审批过程id
     */
    @ApiModelProperty(value = "审批过程id")
    private Long procId;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 审批过程名（1:新增项目, 2:部门审批, 3:施工方上传预算, 4:部门审核, 5:事前审批)
     */
    @Excel(name = "审批过程名", readConverterExp = "审批过程名（1:新增项目, 2:部门审批, 3:施工方上传预算, 4:部门审核, 5:事前审批)")
    @ApiModelProperty(value = "审批过程名 (1:新增项目, 2:部门审批, 3:施工方上传预算, 4:部门审核, 5:事前审批)", example = "1")
    private Long procName;

    /**
     * 审批方(0-学校，1-施工方)
     */
    @Excel(name = "审批方(0-学校，1-施工方)")
    @ApiModelProperty(value = "审批方 (0-学校，1-施工方)", example = "0")
    private Long approver;

    /**
     * 审批部门
     */
    @Excel(name = "审批部门")
    @ApiModelProperty(value = "审批部门")
    private String approvalDep;

    /**
     * 审批用户id
     */
    @Excel(name = "审批用户id")
    @ApiModelProperty(value = "审批用户id", example = "1")
    private Long approvalUserId;

    /**
     * 审批时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "审批时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "审批时间", example = "2024-11-23")
    private Date approvalAt;

    /**
     * 意见
     */
    @Excel(name = "意见")
    @ApiModelProperty(value = "意见")
    private String description;

    /**
     * 是否同意（0:未处理, 1:同意, 2:不同意)
     */
    @Excel(name = "是否同意", readConverterExp = "是否同意（0:未处理, 1:同意, 2:不同意)")
    @ApiModelProperty(value = "是否同意 (0:未处理, 1:同意, 2:不同意)", example = "1")
    private Long isAgree;

    /**
     * 如果下一流程处于部门审批则填写，其他为空
     */
    @Excel(name = "如果下一流程处于部门审批则填写，其他为空")
    @ApiModelProperty(value = "如果下一流程处于部门审批则填写，其他为空")
    private Long nextUserId;

    /**
     * 下一过程id（该值为-1时进入下一个大环节：事前审批）
     */
    @Excel(name = "下一过程id", readConverterExp = "该值为-1时进入下一个大环节：事前审批")
    @ApiModelProperty(value = "下一过程id (该值为-1时进入下一个大环节：事前审批)", example = "-1")
    private Long nextProcId;

    /**
     * 上一过程id
     */
    @Excel(name = "上一过程id")
    @ApiModelProperty(value = "上一过程id")
    private Long lastProcId;

    /**
     * 附件列表
     */
    @Excel(name = "附件列表")
    @ApiModelProperty(value = "附件列表")
    private String attachList;

    /**
     * 项目类型: 1-一般项目, 2-紧急项目
     */
    @Excel(name = "项目类型: 1-一般项目, 2-紧急项目")
    @ApiModelProperty(value = "项目类型 (1-一般项目, 2-紧急项目)", example = "1")
    private Long pjtType;

    /**
     * 审批人信息
     */
    @Excel(name = "审批人信息")
    @ApiModelProperty(value = "审批人信息")
    @TableField(exist = false)
    private ReviewerVO reviewerVO;
}
