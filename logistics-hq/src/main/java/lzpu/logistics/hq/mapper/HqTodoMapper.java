package lzpu.logistics.hq.mapper;

import java.util.HashMap;
import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqTodo;
import org.apache.ibatis.annotations.Param;

/**
 * 待办任务Mapper接口
 *
 * @author lgt
 * @date 2025-01-07
 */
public interface HqTodoMapper extends BaseMapper<HqTodo> {
    /**
     * 查询待办任务
     *
     * @param id 待办任务主键
     * @return 待办任务
     */
    public HqTodo selectHqTodoById(Long id);

    /**
     * 查询待办任务列表
     *
     * @param hqTodo    待办任务
     * @return 待办任务集合
     */
    public List<HqTodo> selectHqTodoList(HqTodo hqTodo);

    /**
     * 新增待办任务
     *
     * @param hqTodo 待办任务
     * @return 结果
     */
    public int insertHqTodo(HqTodo hqTodo);

    /**
     * 修改待办任务
     *
     * @param hqTodo 待办任务
     * @return 结果
     */
    public int updateHqTodo(HqTodo hqTodo);

    /**
     * 删除待办任务
     *
     * @param id 待办任务主键
     * @return 结果
     */
    public int deleteHqTodoById(Long id);

    /**
     * 批量删除待办任务
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqTodoByIds(Long[] ids);

    HashMap<String, Integer> selectTodoCountByUserId(Long userId);
}
