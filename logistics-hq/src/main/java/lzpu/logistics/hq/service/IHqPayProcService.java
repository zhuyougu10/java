package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqPayProc;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 校内支付Service接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface IHqPayProcService extends IService<HqPayProc> {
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
     * 批量删除校内支付
     *
     * @param ids 需要删除的校内支付主键集合
     * @return 结果
     */
    public int deleteHqPayProcByIds(Long[] ids);

    /**
     * 删除校内支付信息
     *
     * @param id 校内支付主键
     * @return 结果
     */
    public int deleteHqPayProcById(Long id);
}
