package lzpu.logistics.hq.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户查询参数的数据传输对象
 */
@Data
@ApiModel(description = "用户查询参数")
public class UserDTO {
    @ApiModelProperty(value = "用户ID", example = "1")
    private Long userId;

    @ApiModelProperty(value = "单位ID", example = "123")
    private Long unitId;

    @ApiModelProperty(value = "用户名，支持模糊查询", example = "张三")
    private String userName;

    @ApiModelProperty(value = "用户昵称，支持模糊查询", example = "小张")
    private String nickName;

    @ApiModelProperty(value = "用户手机号，支持模糊查询", example = "13800138000")
    private String phonenumber;
}
