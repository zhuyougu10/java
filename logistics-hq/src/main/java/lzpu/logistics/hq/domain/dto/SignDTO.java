package lzpu.logistics.hq.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

@ApiModel(description = "会签数据传输对象")
public class SignDTO {

    @ApiModelProperty(value = "项目编号", example = "1")
    private String pjtNumber;

    /**
     * 会签开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "会签开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "会签开始时间", example = "2023-10-01 12:00:00")
    private Date startTime;

    /**
     * 会签完成时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "会签完成时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "会签完成时间", example = "2023-10-01 12:00:00")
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

    @ApiModelProperty("合同金额")
    private BigDecimal contractAmount;

    public String getPjtNumber() {
        return pjtNumber;
    }

    public void setPjtNumber(String pjtNumber) {
        this.pjtNumber = pjtNumber;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(Date finishTime) {
        this.finishTime = finishTime;
    }

    public String getCountersignUrl() {
        return countersignUrl;
    }

    public void setCountersignUrl(String countersignUrl) {
        this.countersignUrl = countersignUrl;
    }

    public String getContractUrl() {
        return contractUrl;
    }

    public void setContractUrl(String contractUrl) {
        this.contractUrl = contractUrl;
    }

    public BigDecimal getContractAmount() {
        return contractAmount;
    }

    public void setContractAmount(BigDecimal contractAmount) {
        this.contractAmount = contractAmount;
    }
}
