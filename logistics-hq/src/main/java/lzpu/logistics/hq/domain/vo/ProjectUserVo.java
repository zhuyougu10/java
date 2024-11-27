package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "项目用户视图对象")
public class ProjectUserVo {
    @ApiModelProperty(value = "用户ID", example = "1")
    private Long userId;

    @ApiModelProperty(value = "用户名", example = "user1")
    private String userName;

    @ApiModelProperty(value = "昵称", example = "Nick1")
    private String nickName;

    @ApiModelProperty(value = "邮箱", example = "user1@example.com")
    private String email;

    @ApiModelProperty(value = "电话号码", example = "12345678901")
    private String phonenumber;

    @ApiModelProperty(value = "性别 (0: 未知, 1: 男, 2: 女)", example = "1")
    private Integer sex;

    @ApiModelProperty(value = "头像URL", example = "http://example.com/avatar.jpg")
    private String avatar;

    @ApiModelProperty(value = "状态 (0: 禁用, 1: 启用)", example = "1")
    private Integer status;
}
