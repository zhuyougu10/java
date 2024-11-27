package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;
import lzpu.logistics.hq.domain.HqUnits;

import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(description = "用户视图对象")
public class UserVO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @Excel(name = "用户序号", type = Excel.Type.EXPORT, cellType = Excel.ColumnType.NUMERIC, prompt = "用户编号")
    @ApiModelProperty(value = "用户ID", example = "1")
    private Long userId;

    /**
     * 用户账号
     */
    @Excel(name = "登录名称")
    @ApiModelProperty(value = "用户账号", example = "admin")
    private String userName;

    /**
     * 用户昵称
     */
    @Excel(name = "用户名称")
    @ApiModelProperty(value = "用户昵称", example = "管理员")
    private String nickName;

    /**
     * 手机号码
     */
    @Excel(name = "手机号码", cellType = Excel.ColumnType.TEXT)
    @ApiModelProperty(value = "手机号码", example = "13800000000")
    private String phonenumber;

    /**
     * 用户头像
     */
    @ApiModelProperty(value = "用户头像URL", example = "http://example.com/avatar.jpg")
    private String avatar;

    /**
     * 密码
     */
    @ApiModelProperty(value = "用户密码", example = "password123")
    private String password;

    /**
     * 帐号状态（0正常 1停用）
     */
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    @ApiModelProperty(value = "帐号状态，0表示正常，1表示停用", example = "0")
    private String status;

    @ApiModelProperty(value = "角色ID")
    private Long roleId;
    /**
     * 单位ID
     */
    private Long unitId;
    /**
     * 单位组
     */
    @ApiModelProperty(value = "单位ID数组", example = "[1, 2, 3]")
    private Long[] unitIds;
    /**
     * 单位列表
     */
    @ApiModelProperty(value = "单位列表")
    private List<HqUnits> units;
}
