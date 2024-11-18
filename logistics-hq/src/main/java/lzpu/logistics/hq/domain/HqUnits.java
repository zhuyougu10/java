   package lzpu.logistics.hq.domain;

   import io.swagger.annotations.ApiModel;
   import io.swagger.annotations.ApiModelProperty;
   import lombok.Data;
   import lombok.EqualsAndHashCode;
   import lombok.Getter;
   import lombok.Setter;
   import lzpu.logistics.common.annotation.Excel;
   import lzpu.logistics.common.core.domain.BaseEntity;

   /**
    * 单位对象 hq_units
    *
    * @author lgt
    * @date 2024-11-17
    */
   @EqualsAndHashCode(callSuper = true)
   @ApiModel(description = "单位对象")
   @Data
   public class HqUnits extends BaseEntity
   {
       private static final long serialVersionUID = 1L;

       /** 编号 */
       @Getter
       @Setter
       @ApiModelProperty(value = "编号", example = "1")
       private Long id;

       /** 单位名称 */
       @Excel(name = "单位名称")
       @ApiModelProperty(value = "单位名称", example = "ABC公司")
       private String unitName;

       /** 地址 */
       @Excel(name = "地址")
       @ApiModelProperty(value = "地址", example = "上海市浦东新区")
       private String address;

       /** 联系人 */
       @Excel(name = "联系人")
       @ApiModelProperty(value = "联系人", example = "张三")
       private String contactPerson;

       /** 联系电话 */
       @Excel(name = "联系电话")
       @ApiModelProperty(value = "联系电话", example = "13800138000")
       private String contactPhone;

       /** 联系邮箱 */
       @Excel(name = "联系邮箱")
       @ApiModelProperty(value = "联系邮箱", example = "zhangsan@example.com")
       private String contactEmail;

       /** 营业执照 */
       @Excel(name = "营业执照")
       @ApiModelProperty(value = "营业执照", example = "http://example.com/license.jpg")
       private String licenseUrl;

       /** 社会统一信用代码 */
       @Excel(name = "社会统一信用代码")
       @ApiModelProperty(value = "社会统一信用代码", example = "123456789012345678")
       private String licenseNumber;

       /** 状态：0-非激活，1-激活 */
       @Excel(name = "状态：0-非激活，1-激活")
       @ApiModelProperty(value = "状态：0-非激活，1-激活", example = "1")
       private Integer statusType;

       /** 单位类型：0-施工单位，1-监理单位 */
       @Excel(name = "单位类型：0-施工单位，1-监理单位")
       @ApiModelProperty(value = "单位类型：0-施工单位，1-监理单位", example = "0")
       private Integer type;

   }
