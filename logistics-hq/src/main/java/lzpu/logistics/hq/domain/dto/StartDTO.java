package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "开始施工 DTO")
public class StartDTO {
    @ApiModelProperty(value = "项目编号", required = true)
    private String pjtNumber;

    @ApiModelProperty(value = "监理方id", required = true)
    private Long supervisorId;

    @ApiModelProperty(value = "监理方用户id", required = true)
    private Long supervisorUserId;
}
