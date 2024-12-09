package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.util.List;

@Data
@ApiModel(description = "学校审核验收项目dto")
public class AuditingCheckDTO {
    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 不合格列表 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格
     */
    @Excel(name = "不合格列表 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格")
    @ApiModelProperty(value = "不合格列表 0.全部合格 1.预算书不合格 2.竣工图不合格 3.结算送审书不合格 例:[1,2] 预算书和竣工图都不合格 全部合格传[0]")
    private List<Long> unqualifiedList;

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

}
