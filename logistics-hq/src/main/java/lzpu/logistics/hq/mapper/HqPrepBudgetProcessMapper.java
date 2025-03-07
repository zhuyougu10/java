package lzpu.logistics.hq.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.vo.ProjectSignVO;
import org.apache.ibatis.annotations.Param;

/**
 * 编制预算审批过程Mapper接口
 *
 * @author lgt
 * @date 2024-11-23
 */
public interface HqPrepBudgetProcessMapper extends BaseMapper<HqPrepBudgetProcess> {
    /**
     * 查询编制预算审批过程
     *
     * @param procId 编制预算审批过程主键
     * @return 编制预算审批过程
     */
    public HqPrepBudgetProcess selectHqPrepBudgetProcessByProcId(Long procId);

    /**
     * 查询编制预算审批过程列表
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 编制预算审批过程集合
     */
    public List<HqPrepBudgetProcess> selectHqPrepBudgetProcessList(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 新增编制预算审批过程
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 结果
     */
    public int insertHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 修改编制预算审批过程
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 结果
     */
    public int updateHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 删除编制预算审批过程
     *
     * @param procId 编制预算审批过程主键
     * @return 结果
     */
    public int deleteHqPrepBudgetProcessByProcId(Integer procId);

    /**
     * 批量删除编制预算审批过程
     *
     * @param procIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqPrepBudgetProcessByProcIds(Integer[] procIds);

    /*
     *   根据项目编号查询项目流程
     * */
    List<HqPrepBudgetProcess> selectProjectFlowWithUsers(String pjtNumber);

    /*
     *   根据项目编号查询待处理的流程
     * */

    HqPrepBudgetProcess selectAllByPjtNumber(String pjtNumber);

    List<ProjectSignVO> selectProjectSignList(@Param("isSign") int isSign);
}
