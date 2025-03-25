package lzpu.logistics.hq.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class ShigoongApprListVO extends BaseEntity {

    private Long id;

    /**
     * 工作记录次数
     */
    @Excel(name = "工作记录次数")
    @ApiModelProperty(value = "工作记录次数")
    private Long checkRound;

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

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date recordTime;

    /**
     * 记录附件url
     */
    @Excel(name = "记录附件url")
    @ApiModelProperty(value = "记录附件url")
    private String attachUrl;

    /**
     * 经办方（0:学校 1监理）
     */
    @Excel(name = "经办方（0学校 1监理）")
    @ApiModelProperty(value = "经办方（0学校 1监理）")
    private Long operatorOrg;

    /**
     * 整改反馈
     */
    @ApiModelProperty(value = "整改反馈")
    private String feedback;
}
