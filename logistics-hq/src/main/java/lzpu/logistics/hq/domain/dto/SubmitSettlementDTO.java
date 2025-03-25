package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

@Data
public class SubmitSettlementDTO {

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

    // 新增字段开始
    /**
     * 工程联系单文件路径
     */
    @Excel(name = "工程联系单文件路径")
    @ApiModelProperty(value = "工程联系单文件路径")
    private String engineeringContactFile;

    /**
     * 签证单文件路径
     */
    @Excel(name = "签证单文件路径")
    @ApiModelProperty(value = "签证单文件路径")
    private String visaFile;

    /**
     * 收方单文件路径
     */
    @Excel(name = "收方单文件路径")
    @ApiModelProperty(value = "收方单文件路径")
    private String receiptFile;
    // 新增字段结束
}
