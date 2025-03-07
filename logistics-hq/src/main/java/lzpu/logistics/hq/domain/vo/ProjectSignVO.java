// 新建ProjectSignVO.java
package lzpu.logistics.hq.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;

import java.util.List;

/**
 * 项目签核信息展示视图对象
 */
@ApiModel("项目签核信息展示视图对象")
@Setter
@Getter
public class ProjectSignVO {
    /**
     * 项目ID
     */
    @ApiModelProperty(value = "项目ID", example = "12345")
    private Long id;

    /**
     * 项目编号
     */
    @ApiModelProperty(value = "项目编号", example = "PROJ-2023-001")
    private String pjtNumber;

    /**
     * 项目名称
     */
    @ApiModelProperty(value = "项目名称", example = "物流中心建设项目")
    private String name;

    /**
     * 负责人ID（关联用户ID）
     */
    @ApiModelProperty(value = "负责人用户ID", example = "1001")
    private Long principalId;

    /**
     * 负责人姓名
     */
    @ApiModelProperty(value = "负责人姓名", example = "张三")
    private String principalName;

    private List<HqPrepBudgetProcess> processList;
}
