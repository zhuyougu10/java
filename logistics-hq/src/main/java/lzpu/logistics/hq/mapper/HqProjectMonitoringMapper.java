package lzpu.logistics.hq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqProjectMonitoring;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 项目监控映射器
 *
 * @author lgt
 * @date 2024-12-20
 */
@Mapper
public interface HqProjectMonitoringMapper extends BaseMapper<HqProjectMonitoring> {

    /**
     * 查询所有监控项及关联项目信息
     *
     * @return 监控列表
     */
    List<HqProjectMonitoring> selectAllMonitoringWithProject();

    /**
     * 根据负责人查询监控项
     *
     * @param principalId 负责人ID
     * @return 监控列表
     */
    List<HqProjectMonitoring> selectMonitoringByPrincipal(@Param("principalId") Long principalId);

    /**
     * 查询紧急监控项(剩余时间小于3天)
     *
     * @return 紧急监控列表
     */
    List<HqProjectMonitoring> selectUrgentMonitoring();

    /**
     * 根据项目ID查询监控状态
     *
     * @param projectId 项目ID
     * @return 监控列表
     */
    List<HqProjectMonitoring> selectMonitoringStatusByProject(@Param("projectId") Long projectId);
}
