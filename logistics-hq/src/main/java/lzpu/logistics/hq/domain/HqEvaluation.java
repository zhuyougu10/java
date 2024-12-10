package lzpu.logistics.hq.domain;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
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
 * 工程评价对象 hq_evaluation
 *
 * @author lgt
 * @date 2024-12-10
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "工程评价对象 hq_evaluation")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqEvaluationMapper.HqEvaluationResult")
public class HqEvaluation extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键 ID */
     @TableId(value = "id", type = IdType.AUTO)
     @ApiModelProperty(value = "主键", required = true)
     private Long id;

    /** 项目编号 */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号")
     private String pjtNumber;

    /** 平均分 */
    @Excel(name = "平均分")
    @ApiModelProperty(value = "平均分")
     private BigDecimal averageScore;

    /** 评分表文件路径 */
    @Excel(name = "评分表文件路径")
    @ApiModelProperty(value = "评分表文件路径")
     private String evaluationFilePath;


}
