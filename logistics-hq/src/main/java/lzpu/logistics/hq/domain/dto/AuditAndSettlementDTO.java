package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

@Data
public class AuditAndSettlementDTO {
    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 不合格列表（1:竣工图不合格, 2:结算送审书不合格, 3:工程联系单不合格, 4:签证单不合格, 5:收方单不合格）
     * 示例：1,3,5 表示竣工图、工程联系单、收方单不合格
     */
    @Excel(name = "不合格列表（1:竣工图, 2:结算送审书, 3:工程联系单, 4:签证单, 5:收方单）")
    @ApiModelProperty(value = "不合格列表（1:竣工图不合格, 2:结算送审书不合格, 3:工程联系单不合格, 4:签证单不合格, 5:收方单不合格）")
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
     * 工程联系单整改意见
     */
    @Excel(name = "工程联系单整改意见")
    @ApiModelProperty(value = "工程联系单整改意见")
    private String engineeringContactOpinion;

    /**
     * 签证单整改意见
     */
    @Excel(name = "签证单整改意见")
    @ApiModelProperty(value = "签证单整改意见")
    private String visaOpinion;

    /**
     * 收方单整改意见
     */
    @Excel(name = "收方单整改意见")
    @ApiModelProperty(value = "收方单整改意见")
    private String receiptOpinion;
}

