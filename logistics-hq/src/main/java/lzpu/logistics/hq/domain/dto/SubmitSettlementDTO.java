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
    private String completionDrawing;

    /**
     * 结算送审书文件路径
     */
    @Excel(name = "结算送审书文件路径")
    @ApiModelProperty(value = "结算送审书文件路径")
    private String settlementFile;
}
