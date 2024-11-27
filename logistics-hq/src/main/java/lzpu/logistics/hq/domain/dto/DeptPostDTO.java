package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "部门岗位数据传输对象")
public class DeptPostDTO {
    @ApiModelProperty(value = "部门ID", example = "1")
    private Long deptId;

    @ApiModelProperty(value = "岗位ID", example = "1")
    private Long postId;
}
