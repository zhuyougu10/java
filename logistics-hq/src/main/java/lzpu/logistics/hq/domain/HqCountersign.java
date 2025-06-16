package lzpu.logistics.hq.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 合同会签信息对象 hq_countersign
 *
 * @author lgt
 * @date 2024-11-26
 */
@Setter
@Getter
@ToString
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqCountersignMapper.HqCountersignResult")
@ApiModel(description = "合同会签信息对象")
public class HqCountersign extends BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会签流水号id
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "会签流水号id", example = "1")
    private Long id;

    /**
     * 流程状态（1: 合同会签 2: 合同签订 3 施工）
     */
    @Excel(name = "流程状态", readConverterExp = "1: 合同会签 2: 合同签订 3 施工")
    @ApiModelProperty(value = "流程状态 (1: 合同会签 2: 合同签订 3 施工)", example = "1")
    private Long processStatus;

    /**
     * 会签开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "会签开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "会签开始时间", example = "2024-11-26 12:00:00")
    private Date startTime;

    /**
     * 会签完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "会签完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "会签完成时间", example = "2024-11-26 12:00:00")
    private Date finishTime;

    /**
     * 合同会签单url
     */
    @Excel(name = "合同会签单url")
    @ApiModelProperty(value = "合同会签单url", example = "http://example.com/countersign.pdf")
    private String countersignUrl;

    /**
     * 合同url
     */
    @Excel(name = "合同url")
    @ApiModelProperty(value = "合同url", example = "http://example.com/contract.pdf")
    private String contractUrl;

    /**
     * 合同金额 (不映射到数据库)
     */
    @TableField(exist = false)
    @ApiModelProperty(value = "合同金额")
    private BigDecimal contractAmount;

    /**
     * 经办方（0:“学校方”、1:“施工方”、2:“监理方”）
     */
    @Excel(name = "经办方", readConverterExp = "0=:“学校方”、1:“施工方”、2:“监理方”")
    @ApiModelProperty(value = "经办方 (0: 学校方 1: 施工方)", example = "0")
    private Long operatorOrg;

    /**
     * 经办人id
     */
    @Excel(name = "经办人id")
    @ApiModelProperty(value = "经办人id", example = "1")
    private Long approvalUserId;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    @ApiModelProperty(value = "项目编号", example = "PJT-001")
    private String pjtNumber;

    @Excel(name = "监理单位ID")
    @ApiModelProperty(value = "监理单位")
    @TableField(exist = false)
    private String supervisorName;
    @ApiModelProperty(value = "监理人")
    @TableField(exist = false)
    private String supervisorUserName;

    @TableField(exist = false)
    private Boolean principalNotified;

    /**
     * 校方负责人确认时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "校方负责人确认时间")
    private LocalDateTime principalSignedAt;

    /**
     * 施工方负责人确认时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "施工方负责人确认时间")
    private LocalDateTime conManagerSignedAt;

    public Boolean getPrincipalNotified() {
        return principalNotified;
    }

    public void setPrincipalNotified(Boolean principalNotified) {
        this.principalNotified = principalNotified;
    }

    public Double getContractAmount() {
        return contractAmount != null ? contractAmount.doubleValue() : null;
    }

    public void setContractAmount(Double contractAmount) {
        this.contractAmount = contractAmount != null ? BigDecimal.valueOf(contractAmount) : null;
    }
}
