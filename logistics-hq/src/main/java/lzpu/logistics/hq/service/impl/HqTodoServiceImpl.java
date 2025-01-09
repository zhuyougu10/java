package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.HashMap;
import java.util.List;

import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqTodoMapper;
import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.service.IHqTodoService;

/**
 * 待办任务Service业务层处理
 *
 * @author lgt
 * @date 2025-01-07
 */
@Service
public class HqTodoServiceImpl extends ServiceImpl<HqTodoMapper, HqTodo> implements IHqTodoService {
    @Autowired
    private HqTodoMapper hqTodoMapper;

    /**
     * 查询待办任务
     *
     * @param id 待办任务主键
     * @return 待办任务
     */
    @Override
    public HqTodo selectHqTodoById(Long id) {
        return hqTodoMapper.selectHqTodoById(id);
    }

    /**
     * 查询待办任务列表
     *
     * @param hqTodo 待办任务
     * @return 待办任务
     */
    @Override
    public List<HqTodo> selectHqTodoList(HqTodo hqTodo) {
        return hqTodoMapper.selectHqTodoList(hqTodo);
    }

    /**
     * 新增待办任务
     *
     * @param hqTodo 待办任务
     * @return 结果
     */
    @Override
    public int insertHqTodo(HqTodo hqTodo) {

        return hqTodoMapper.insertHqTodo(hqTodo);
    }

    /**
     * 修改待办任务
     *
     * @param hqTodo 待办任务
     * @return 结果
     */
    @Override
    public int updateHqTodo(HqTodo hqTodo) {
        hqTodo.setUpdateTime(DateUtils.getNowDate());
        return hqTodoMapper.updateHqTodo(hqTodo);
    }

    /**
     * 批量删除待办任务
     *
     * @param ids 需要删除的待办任务主键
     * @return 结果
     */
    @Override
    public int deleteHqTodoByIds(Long[] ids) {
        return hqTodoMapper.deleteHqTodoByIds(ids);
    }

    /**
     * 删除待办任务信息
     *
     * @param id 待办任务主键
     * @return 结果
     */
    @Override
    public int deleteHqTodoById(Long id) {
        return hqTodoMapper.deleteHqTodoById(id);
    }

    @Override
    public HashMap<String, Integer> todoCount() {
        return hqTodoMapper.selectTodoCountByUserId(SecurityUtils.getUserId());
    }
}
