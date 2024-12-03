package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

@Data
public class AddShigoongApprDTO {
    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    /**
     * 执行人员名单(传nickName,顿号隔开)
     */
    @Excel(name = "执行人员名单(传nickName,顿号隔开)")
    @ApiModelProperty(value = "执行人员名单(传nickName,顿号隔开)")
    private String checkPeopleIdList;

    /**
     * 记录内容
     */
    @Excel(name = "记录内容")
    @ApiModelProperty(value = "记录内容")
    private String content;

    /**
     * 记录附件url
     */
    @Excel(name = "记录附件url")
    @ApiModelProperty(value = "记录附件url")
    private String attachUrl;

    /**
     * 备注
     */
    @Excel(name = "备注")
    @ApiModelProperty(value = "备注")
    private String remark;


}
