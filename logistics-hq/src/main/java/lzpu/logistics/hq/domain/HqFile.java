package lzpu.logistics.hq.domain;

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
 * 常用文件对象 hq_file
 *
 * @author lgt
 * @date 2025-03-04
 */


@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "常用文件对象 hq_file")
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqFileMapper.HqFileResult")
public class HqFile extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 文件ID */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
     private Long id;

    /** 文件名 */
    @Excel(name = "文件名")
    @ApiModelProperty(value = "文件名")
     private String fileName;

    /** 存储路径 */
    @Excel(name = "存储路径")
    @ApiModelProperty(value = "存储路径")
     private String filePath;


}
