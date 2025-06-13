package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.math.BigDecimal;

/**
 * 项目变更对象 hq_project_change
 *
 * @author gpt
 * @date 2024-07-26
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "项目变更对象 hq_project_change")
@TableName("hq_project_change")
public class HqProjectChange extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键", required = true)
    private Long id;

    /**
     * 项目ID
     */
    @Excel(name = "项目ID")
    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    /**
     * 变更原因、内容(做法)
     */
    @Excel(name = "变更原因、内容(做法)")
    @ApiModelProperty(value = "变更原因、内容(做法)")
    private String reason;

    /**
     * 变更工程量
     */
    @Excel(name = "变更工程量")
    @ApiModelProperty(value = "变更工程量")
    private String quantity;

    /**
     * 变更金额
     */
    @Excel(name = "变更金额")
    @ApiModelProperty(value = "变更金额")
    private BigDecimal amount;

    /**
     * 状态（0：待审核，1：审核通过，2：审核不通过）
     */
    @Excel(name = "状态", readConverterExp = "0=待审核,1=审核通过,2=审核不通过")
    @ApiModelProperty(value = "状态（0：待审核，1：审核通过，2：审核不通过）")
    private String status;
} 