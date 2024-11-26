package lzpu.logistics.hq.domain;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import lzpu.logistics.common.annotation.Excel;
import org.apache.commons.lang3.builder.ToStringStyle;


/**
 * 合同会签信息对象 hq_countersign
 *
 * @author lgt
 * @date 2024-11-26
 */
@Setter
@Getter
@TableName(resultMap = "lzpu.logistics.hq.mapper.HqCountersignMapper.HqCountersignResult")
public class HqCountersign implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 会签流水号id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程状态（1: 合同会签 2: 合同签订 3 施工）
     */
    @Excel(name = "流程状态", readConverterExp = "1: 合同会签 2: 合同签订 3 施工")
    private Long processStatus;

    /**
     * 会签开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Excel(name = "会签开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date startTime;

    /**
     * 会签完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    @Excel(name = "会签完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date finishTime;

    /**
     * 合同会签单url
     */
    @Excel(name = "合同会签单url")
    private String countersignUrl;

    /**
     * 合同url
     */
    @Excel(name = "合同url")
    private String contractUrl;

    /**
     * 经办方（0:“学校方”、1:“施工方”、2:“监理方”）
     */
    @Excel(name = "经办方", readConverterExp = "0=:“学校方”、1:“施工方”、2:“监理方”")
    private Long operatorOrg;

    /**
     * 经办人id
     */
    @Excel(name = "经办人id")
    private Long approvalUserId;

    /**
     * 项目编号
     */
    @Excel(name = "项目编号")
    private String pjtNumber;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("processStatus", getProcessStatus())
                .append("startTime", getStartTime())
                .append("finishTime", getFinishTime())
                .append("countersignUrl", getCountersignUrl())
                .append("contractUrl", getContractUrl())
                .append("operatorOrg", getOperatorOrg())
                .append("approvalUserId", getApprovalUserId())
                .append("pjtNumber", getPjtNumber())
                .toString();
    }
}
