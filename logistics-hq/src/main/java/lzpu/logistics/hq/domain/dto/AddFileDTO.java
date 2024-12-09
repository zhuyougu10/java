package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

@Data
@ApiModel(description = "施工方上传附件dto")
public class AddFileDTO {
    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;
    /**
     * 预算书
     */
    @Excel(name = "预算书")
    @ApiModelProperty(value = "预算书 为空默认读取预算上传的文件")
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


}
