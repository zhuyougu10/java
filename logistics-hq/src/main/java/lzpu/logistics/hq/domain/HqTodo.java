package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 待办任务对象 hq_todo
 *
 * @author lgt
 * @date 2025-01-07
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "待办任务对象 hq_todo")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqTodoMapper.HqTodoResult")
public class HqTodo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 任务id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 项目id
     */
    @Excel(name = "项目id")
    @ApiModelProperty(value = "项目id")
    private Long projId;

    /**
     * 流程id
     */
    private String processName;

    /**
     * 待办人id
     */
    @Excel(name = "待办人id")
    @ApiModelProperty(value = "待办人id")
    private Long userId;
    /**
     * 待办人姓名
     */
    @Excel(name = "待办人姓名")
    @ApiModelProperty(value = "待办人姓名")
    private String nickName;

    /**
     * 任务内容
     */
    @Excel(name = "任务内容")
    @ApiModelProperty(value = "任务内容")
    private String content;

    /**
     * 任务状态（0待办1完成）
     */
    @Excel(name = "任务状态", readConverterExp = "0=待办1完成")
    @ApiModelProperty(value = "任务状态")
    private Integer status;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    @TableField(exist = false)
    private String title;

    /**
     * 项目类型
     */
    @ApiModelProperty(value = "项目类型")
    @TableField(exist = false)
    private Integer projType;

}
