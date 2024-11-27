package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "审核人视图对象")
public class ReviewerVO {
    @ApiModelProperty(value = "用户ID", example = "1")
    private String userId;

    @ApiModelProperty(value = "用户名", example = "user1")
    private String userName;

    @ApiModelProperty(value = "昵称", example = "Nick1")
    private String nickName;

    @ApiModelProperty(value = "电话号码", example = "12345678901")
    private String phonenumber;
}

