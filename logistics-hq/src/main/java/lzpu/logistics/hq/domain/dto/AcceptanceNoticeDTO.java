package lzpu.logistics.hq.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.util.Date;

@Data
public class AcceptanceNoticeDTO {
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "验收时间", width = 30, dateFormat = "yyyy-MM-dd")
    @ApiModelProperty(value = "验收时间")
    private Date checkTime;
    @ApiModelProperty(value = "验收地点")
    private String checkAddress;
}
