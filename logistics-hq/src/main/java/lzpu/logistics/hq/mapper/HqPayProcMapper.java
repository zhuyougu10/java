package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqPayProc;

/**
 * 校内支付Mapper接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface HqPayProcMapper extends BaseMapper<HqPayProc> {
    /**
     * 查询校内支付
     *
     * @param id 校内支付主键
     * @return 校内支付
     */
    public HqPayProc selectHqPayProcById(Long id);

    /**
     * 查询校内支付列表
     *
     * @param hqPayProc 校内支付
     * @return 校内支付集合
     */
    public List<HqPayProc> selectHqPayProcList(HqPayProc hqPayProc);

    /**
     * 新增校内支付
     *
     * @param hqPayProc 校内支付
     * @return 结果
     */
    public int insertHqPayProc(HqPayProc hqPayProc);

    /**
     * 修改校内支付
     *
     * @param hqPayProc 校内支付
     * @return 结果
     */
    public int updateHqPayProc(HqPayProc hqPayProc);

    /**
     * 删除校内支付
     *
     * @param id 校内支付主键
     * @return 结果
     */
    public int deleteHqPayProcById(Long id);

    /**
     * 批量删除校内支付
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqPayProcByIds(Long[] ids);
}
