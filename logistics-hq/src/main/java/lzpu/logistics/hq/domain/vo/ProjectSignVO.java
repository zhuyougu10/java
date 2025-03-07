// 新建ProjectSignVO.java
package lzpu.logistics.hq.domain.vo;

import lombok.Getter;
import lombok.Setter;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;

import java.util.List;

@Setter
@Getter
public class ProjectSignVO {
    private Long id;
    private String pjtNumber;
    private String name;
    private Long principalId;
    private String principalName;
    private String approvalDep;
    private List<HqPrepBudgetProcess> processList;

}
