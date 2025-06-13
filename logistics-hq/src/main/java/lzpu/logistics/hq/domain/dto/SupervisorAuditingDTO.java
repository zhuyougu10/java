package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "监理方审核验收信息")
public class SupervisorAuditingDTO {
    @ApiModelProperty(value = "项目编号")
    private String pjtNumber;

    @ApiModelProperty(value = "验收报告")
    private String checkFile;

    @ApiModelProperty(value = "监理方验收状态1-合格 2-基本合格 3-不合格")
    private Long checkStatus;

    @ApiModelProperty(value = "监理方验收内容 合格不用填，基本合格和不合格需要填")
    private String checkContent;

    @ApiModelProperty(value = "监理方验收整改内容 基本合格需要填")
    private String rectificationContent;
}
