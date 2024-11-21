package lzpu.logistics.hq.domain.dto;

import lombok.Data;
import lzpu.logistics.common.annotation.Excel;

@Data
public class BudgetDto {
       /** 项目ID */
    private Long id;

    /** 项目编号 */
    @Excel(name = "项目编号")
    private String pjtNumber;

    /** 项目名称 */
    @Excel(name = "项目名称")
    private String name;

    /** 项目负责人id */
    @Excel(name = "项目负责人id")
    private Long principalId;

       /** 施工单位ID */
    @Excel(name = "施工单位ID")
    private Long contractorId;

    /** 监理单位ID */
    @Excel(name = "监理单位ID")
    private Long supervisorId;

}
