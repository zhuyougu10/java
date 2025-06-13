package lzpu.logistics.hq.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 验收对象 hq_check_list
 *
 * @author lgt
 * @date 2024-12-09
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "验收对象 hq_check")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqCheckMapper.HqCheckResult")
public class HqCheck extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 验收表id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 验收状态（1.验收申请 2.材料审核3.竣工验收）
     */
    @Excel(name = "验收状态", readConverterExp = "1=.验收申请,2=.材料审核3.竣工验收")
    @ApiModelProperty(value = "验收状态")
    private Long status;

    /**
     * 预算书
     */
    @Excel(name = "预算书")
    @ApiModelProperty(value = "预算书")
    private String budgetFile;

    /**
     * 竣工图
     */
    @Excel(name = "竣工图")
    @ApiModelProperty(value = "竣工图")
    private String completionFile;

    /**
     * 结算送审书
     */
    @Excel(name = "结算送审书")
    @ApiModelProperty(value = "结算送审书")
    private String settlementFile;

    /**
     * 不合格列表 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格
     */
    @Excel(name = "不合格列表 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格")
    @ApiModelProperty(value = "不合格列表 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格")
    private String unqualifiedList;

    /**
     * 预算书整改意见
     */
    @Excel(name = "预算书整改意见")
    @ApiModelProperty(value = "预算书整改意见")
    private String budgetOpinion;

    /**
     * 竣工图整改意见
     */
    @Excel(name = "竣工图整改意见")
    @ApiModelProperty(value = "竣工图整改意见")
    private String completionOpinion;

    /**
     * 结算送审书整改意见
     */
    @Excel(name = "结算送审书整改意见")
    @ApiModelProperty(value = "结算送审书整改意见")
    private String settlementOpinion;

    /**
     * 经办单位（经办单位0学校 1施工 2监理）
     */
    @Excel(name = "经办单位", readConverterExp = "经办单位0学校 1施工 2监理")
    @ApiModelProperty(value = "经办单位 0学校 1施工 2监理")
    private Long checkUnit;

    /**
     * 验收报告
     */
    @Excel(name = "验收报告")
    @ApiModelProperty(value = "验收报告")
    private String checkFile;

    @ApiModelProperty(value = "监理方验收状态1-合格 2基本合格 3不合格")
    private Long checkStatus;

    @ApiModelProperty(value = "监理方验收内容")
    private String checkContent;

    @ApiModelProperty(value = "监理方验收整改内容")
    private String rectificationContent;

    /**
     * 验收时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "验收时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "验收时间")
    private Date checkTime;

    @ApiModelProperty(value = "验收地点")
    @TableField(value = "check_address", fill = FieldFill.UPDATE)
    private String checkAddress;

}
