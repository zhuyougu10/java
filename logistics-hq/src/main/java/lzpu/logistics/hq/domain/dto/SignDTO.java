package lzpu.logistics.hq.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

import java.util.Date;

@Data
public class SignDTO {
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
}
