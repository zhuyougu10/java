package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@ApiModel(description = "包装数据传输对象")
public class PackDTO {

    @NotBlank(message = "项目名称不能为空")
    @ApiModelProperty(value = "项目名称", required = true, example = "物流项目")
    private String pjtName;

    @NotNull(message = "项目ID不能为空")
    @Size(min = 2, message = "项目ID数组不能少于2")
    @ApiModelProperty(value = "项目ID列表", required = true, example = "[1, 2]")
    private List<Long> pjtIds;
}
