package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 项目完工DTO
 *
 * @author lgt
 * @date 2024-12-20
 */
@Data
@ApiModel(value = "ProjectFinishedDto", description = "项目完工参数")
public class ProjectFinishedDto {

    /** 项目编号 */
    @NotBlank(message = "项目编号不能为空")
    @ApiModelProperty(value = "项目编号", required = true, example = "SW202500012")
    private String pjtNumber;
}

