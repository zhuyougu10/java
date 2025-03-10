package lzpu.logistics.hq.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 施工审批流程信息对象 hq_shigoong_appr
 *
 * @author lgt
 * @date 2024-11-28
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "施工审批流程信息对象 hq_shigoong_appr")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqShigoongApprMapper.HqShigoongApprResult")
public class HqShigoongAppr extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 施工记录信息id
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
    private String description;

    /**
     * 经办方（0:学校 1监理）
     */
    @Excel(name = "经办方", readConverterExp = "0=:学校,1=监理")
    @ApiModelProperty(value = "经办方")
    private Long operatorOrg;

    /**
     * 完工状态 0否 1是
     */
    @Excel(name = "完工状态 0否 1是")
    @ApiModelProperty(value = "完工状态 0否 1是")
    private Long isFinish;

    /**
     * 整改反馈
     */
    @ApiModelProperty(value = "整改反馈")
    private String feedback;

    @TableField(exist = false)
    private Integer push;


}
