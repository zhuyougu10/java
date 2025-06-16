package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqEvaluationMapper;
import lzpu.logistics.hq.domain.HqEvaluation;
import lzpu.logistics.hq.service.IHqEvaluationService;
import lzpu.logistics.hq.event.EngineeringEvaluatedEvent;
import org.springframework.context.ApplicationEventPublisher;

/**
 * 工程评价Service业务层处理
 *
 * @author lgt
 * @date 2024-12-10
 */
@Service
public class HqEvaluationServiceImpl extends ServiceImpl<HqEvaluationMapper, HqEvaluation> implements IHqEvaluationService {
    @Autowired
    private HqEvaluationMapper hqEvaluationMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    /**
     * 查询工程评价
     *
     * @param id 工程评价主键
     * @return 工程评价
     */
    @Override
    public HqEvaluation selectHqEvaluationById(Long id) {
        return hqEvaluationMapper.selectHqEvaluationById(id);
    }

    /**
     * 查询工程评价列表
     *
     * @param hqEvaluation 工程评价
     * @return 工程评价
     */
    @Override
    public List<HqEvaluation> selectHqEvaluationList(HqEvaluation hqEvaluation) {
        return hqEvaluationMapper.selectHqEvaluationList(hqEvaluation);
    }

    /**
     * 新增工程评价
     *
     * @param hqEvaluation 工程评价
     * @return 结果
     */
    @Override
    public int insertHqEvaluation(HqEvaluation hqEvaluation) {
        return hqEvaluationMapper.insertHqEvaluation(hqEvaluation);
    }

    @Override
    public HqEvaluation selectHqEvaluationByNumber(String pjtNumber) {
        return getOne(new LambdaQueryWrapper<HqEvaluation>().eq(HqEvaluation::getPjtNumber, pjtNumber));
    }

    /**
     * 修改工程评价
     *
     * @param hqEvaluation 工程评价
     * @return 结果
     */
    @Override
    public int updateHqEvaluation(HqEvaluation hqEvaluation) {
        hqEvaluation.setUpdateTime(DateUtils.getNowDate());
        return hqEvaluationMapper.updateHqEvaluation(hqEvaluation);
    }

    /**
     * 批量删除工程评价
     *
     * @param ids 需要删除的工程评价主键
     * @return 结果
     */
    @Override
    public int deleteHqEvaluationByIds(Long[] ids) {
        return hqEvaluationMapper.deleteHqEvaluationByIds(ids);
    }

    /**
     * 删除工程评价信息
     *
     * @param id 工程评价主键
     * @return 结果
     */
    @Override
    public int deleteHqEvaluationById(Long id) {
        HqEvaluation hqEvaluation = getById(id);
        if (hqEvaluation != null) {
            eventPublisher.publishEvent(new EngineeringEvaluatedEvent(this, hqEvaluation));
        }
        return baseMapper.deleteById(id);
    }
}
