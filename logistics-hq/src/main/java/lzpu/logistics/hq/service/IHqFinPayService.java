package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqFinPay;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 财务支付Service接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface IHqFinPayService extends IService<HqFinPay> {
    /**
     * 查询财务支付
     *
     * @param id 财务支付主键
     * @return 财务支付
     */
    public HqFinPay selectHqFinPayById(Long id);

    /**
     * 查询财务支付列表
     *
     * @param hqFinPay 财务支付
     * @return 财务支付集合
     */
    public List<HqFinPay> selectHqFinPayList(HqFinPay hqFinPay);

    /**
     * 新增财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    public int insertHqFinPay(HqFinPay hqFinPay);

    /**
     * 修改财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    public int updateHqFinPay(HqFinPay hqFinPay);

    /**
     * 批量删除财务支付
     *
     * @param ids 需要删除的财务支付主键集合
     * @return 结果
     */
    public int deleteHqFinPayByIds(Long[] ids);

    /**
     * 删除财务支付信息
     *
     * @param id 财务支付主键
     * @return 结果
     */
    public int deleteHqFinPayById(Long id);
}
