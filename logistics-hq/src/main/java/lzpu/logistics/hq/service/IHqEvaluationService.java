package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqEvaluation;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 工程评价Service接口
 *
 * @author lgt
 * @date 2024-12-10
 */
public interface IHqEvaluationService extends IService<HqEvaluation> {
    /**
     * 查询工程评价
     *
     * @param id 工程评价主键
     * @return 工程评价
     */
    public HqEvaluation selectHqEvaluationById(Long id);

    /**
     * 查询工程评价列表
     *
     * @param hqEvaluation 工程评价
     * @return 工程评价集合
     */
    public List<HqEvaluation> selectHqEvaluationList(HqEvaluation hqEvaluation);

    /**
     * 新增工程评价
     *
     * @param hqEvaluation 工程评价
     * @return 结果
     */
    public int insertHqEvaluation(HqEvaluation hqEvaluation);

    /**
     * 修改工程评价
     *
     * @param hqEvaluation 工程评价
     * @return 结果
     */
    public int updateHqEvaluation(HqEvaluation hqEvaluation);

    /**
     * 批量删除工程评价
     *
     * @param ids 需要删除的工程评价主键集合
     * @return 结果
     */
    public int deleteHqEvaluationByIds(Long[] ids);

    /**
     * 删除工程评价信息
     *
     * @param id 工程评价主键
     * @return 结果
     */
    public int deleteHqEvaluationById(Long id);

    HqEvaluation selectHqEvaluationByNumber(String pjtNumber);
}
