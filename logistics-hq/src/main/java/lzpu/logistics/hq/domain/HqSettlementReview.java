package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;


/**
 * 结算送审对象 hq_settlement_review
 *
 * @author lgt
 * @date 2024-12-10
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "结算送审对象 hq_settlement_review")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqSettlementReviewMapper.HqSettlementReviewResult")
public class HqSettlementReview extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID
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
     * 竣工图文件路径
     */
    @Excel(name = "竣工图文件路径")
    @ApiModelProperty(value = "竣工图文件路径")
    private String completionFile;

    /**
     * 结算送审书文件路径
     */
    @Excel(name = "结算送审书文件路径")
    @ApiModelProperty(value = "结算送审书文件路径")
    private String settlementFile;

    /**
     * 不合格列表  1.竣工图不合格 2.结算送审书不合格 例:1,2 预算书和竣工图都不合格
     */
    @Excel(name = "不合格列表  1.竣工图不合格 2.结算送审书不合格 例:1,2 预算书和竣工图都不合格")
    @ApiModelProperty(value = "不合格列表  1.竣工图不合格 2.结算送审书不合格 例:1,2 预算书和竣工图都不合格")
    private String unqualifiedList;

    /**
     * 结算送审书整改意见
     */
    @Excel(name = "结算送审书整改意见")
    @ApiModelProperty(value = "结算送审书整改意见")
    private String settlementOpinion;

    /**
     * 竣工图整改意见
     */
    @Excel(name = "竣工图整改意见")
    @ApiModelProperty(value = "竣工图整改意见")
    private String completionOpinion;

    /**
     * 送审状态 1.待审核 2.审核通过 3.已提交内审 4.内审完成 5.已转交纸质材料
     */
    @Excel(name = "送审状态 1.待审核 2.审核通过 3.已提交内审 4.内审完成 5.已转交纸质材料")
    @ApiModelProperty(value = "送审状态 1.待审核 2.审核通过 3.已提交内审 4.内审完成 5.已转交纸质材料")
    private Long submissionStatus;

    /**
     * 经办方（0:“学校方”、1:“施工方”、2:“内审方”）
     */
    @Excel(name = "经办方", readConverterExp = "0=学校方,1=施工方,2=内审方")
    @ApiModelProperty(value = "经办方（0:“学校方”、1:“施工方”、2:“内审方”）")
    private Long operatorOrg;

    /**
     * 工程联系单文件路径
     */
    @Excel(name = "工程联系单文件路径")
    @ApiModelProperty(value = "工程联系单文件路径")
    private String engineeringContactFile;

    /**
     * 工程联系单整改意见
     */
    @Excel(name = "工程联系单整改意见")
    @ApiModelProperty(value = "工程联系单整改意见")
    private String engineeringContactOpinion;

    /**
     * 签证单文件路径
     */
    @Excel(name = "签证单文件路径")
    @ApiModelProperty(value = "签证单文件路径")
    private String visaFile;

    /**
     * 签证单整改意见
     */
    @Excel(name = "签证单整改意见")
    @ApiModelProperty(value = "签证单整改意见")
    private String visaOpinion;

    /**
     * 收方单文件路径
     */
    @Excel(name = "收方单文件路径")
    @ApiModelProperty(value = "收方单文件路径")
    private String receiptFile;

    /**
     * 收方单整改意见
     */
    @Excel(name = "收方单整改意见")
    @ApiModelProperty(value = "收方单整改意见")
    private String receiptOpinion;

    @Excel(name = "审结结果附件")
    @ApiModelProperty(value = "审结结果附件")
    private String internalAuditFile;

    @Excel(name = "审结金额")
    @ApiModelProperty(value = "审结金额")
    private BigDecimal finalAuditedAmount;

    @Excel(name = "核减率")
    @ApiModelProperty(value = "核减率(%)")
    private BigDecimal reductionRate;
}
