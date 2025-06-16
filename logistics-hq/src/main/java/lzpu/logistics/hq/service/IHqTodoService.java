package lzpu.logistics.hq.service;

import java.util.HashMap;
import java.util.List;
import lzpu.logistics.hq.domain.HqTodo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 待办任务Service接口
 *
 * @author lgt
 * @date 2025-01-07
 */
public interface IHqTodoService extends IService<HqTodo> {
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
     * 批量删除待办任务
     *
     * @param ids 需要删除的待办任务主键集合
     * @return 结果
     */
    public int deleteHqTodoByIds(Long[] ids);

    /**
     * 删除待办任务信息
     *
     * @param id 待办任务主键
     * @return 结果
     */
    public int deleteHqTodoById(Long id);

    /**
     * 获取用户待办数量
     * @param userId 用户ID
     * @return 结果
     */
    HashMap<String, Integer> todoCount(Long userId);
}
