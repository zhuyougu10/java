package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.util.Date;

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
     * 记录时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "记录时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "记录时间")
    private Date recordTime;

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

    /**
     * 经办方（0:学校 1监理）
     */
    @Excel(name = "经办方（0学校 1监理）")
    @ApiModelProperty(value = "经办方（0学校 1监理）")
    private Long operatorOrg;
}
