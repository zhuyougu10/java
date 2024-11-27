package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "岗位视图对象")
public class PostVO {
    @ApiModelProperty(value = "岗位ID")
    private Long postId;
    @ApiModelProperty(value = "岗位名")
    private String postName;
}
