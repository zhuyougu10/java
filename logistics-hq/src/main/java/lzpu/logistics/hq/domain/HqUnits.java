   package lzpu.logistics.hq.domain;

   import io.swagger.annotations.ApiModel;
   import io.swagger.annotations.ApiModelProperty;
   import org.apache.commons.lang3.builder.ToStringBuilder;
   import org.apache.commons.lang3.builder.ToStringStyle;
   import lzpu.logistics.common.annotation.Excel;
   import lzpu.logistics.common.core.domain.BaseEntity;

   /**
    * 单位对象 hq_units
    *
    * @author lgt
    * @date 2024-11-17
    */
   @ApiModel(description = "单位对象")
   public class HqUnits extends BaseEntity
   {
       private static final long serialVersionUID = 1L;

       /** 编号 */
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

       public void setId(Long id)
       {
           this.id = id;
       }

       public Long getId()
       {
           return id;
       }

       public void setUnitName(String unitName)
       {
           this.unitName = unitName;
       }

       public String getUnitName()
       {
           return unitName;
       }

       public void setAddress(String address)
       {
           this.address = address;
       }

       public String getAddress()
       {
           return address;
       }

       public void setContactPerson(String contactPerson)
       {
           this.contactPerson = contactPerson;
       }

       public String getContactPerson()
       {
           return contactPerson;
       }

       public void setContactPhone(String contactPhone)
       {
           this.contactPhone = contactPhone;
       }

       public String getContactPhone()
       {
           return contactPhone;
       }

       public void setContactEmail(String contactEmail)
       {
           this.contactEmail = contactEmail;
       }

       public String getContactEmail()
       {
           return contactEmail;
       }

       public void setLicenseNumber(String licenseNumber)
       {
           this.licenseNumber = licenseNumber;
       }

       public String getLicenseNumber()
       {
           return licenseNumber;
       }

       public void setStatusType(Integer statusType)
       {
           this.statusType = statusType;
       }

       public Integer getStatusType()
       {
           return statusType;
       }

       public void setType(Integer type)
       {
           this.type = type;
       }

       public Integer getType()
       {
           return type;
       }

       @Override
       public String toString() {
           return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
               .append("id", getId())
               .append("unitName", getUnitName())
               .append("address", getAddress())
               .append("contactPerson", getContactPerson())
               .append("contactPhone", getContactPhone())
               .append("contactEmail", getContactEmail())
               .append("licenseNumber", getLicenseNumber())
               .append("statusType", getStatusType())
               .append("type", getType())
               .append("createTime", getCreateTime())
               .append("updateTime", getUpdateTime())
               .toString();
       }
   }
