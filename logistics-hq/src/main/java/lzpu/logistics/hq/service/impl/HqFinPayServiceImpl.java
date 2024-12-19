package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
        import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqFinPayMapper;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.service.IHqFinPayService;

/**
 * 财务支付Service业务层处理
 *
 * @author lgt
 * @date 2024-12-19
 */
@Service
public class HqFinPayServiceImpl extends ServiceImpl<HqFinPayMapper, HqFinPay> implements IHqFinPayService {
    @Autowired
    private HqFinPayMapper hqFinPayMapper;

    /**
     * 查询财务支付
     *
     * @param id 财务支付主键
     * @return 财务支付
     */
    @Override
    public HqFinPay selectHqFinPayById(Long id) {
        return hqFinPayMapper.selectHqFinPayById(id);
    }

    /**
     * 查询财务支付列表
     *
     * @param hqFinPay 财务支付
     * @return 财务支付
     */
    @Override
    public List<HqFinPay> selectHqFinPayList(HqFinPay hqFinPay) {
        return hqFinPayMapper.selectHqFinPayList(hqFinPay);
    }

    /**
     * 新增财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    @Override
    public int insertHqFinPay(HqFinPay hqFinPay) {
                hqFinPay.setCreateTime(DateUtils.getNowDate());
            return hqFinPayMapper.insertHqFinPay(hqFinPay);
    }

    /**
     * 修改财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    @Override
    public int updateHqFinPay(HqFinPay hqFinPay) {
                hqFinPay.setUpdateTime(DateUtils.getNowDate());
        return hqFinPayMapper.updateHqFinPay(hqFinPay);
    }

    /**
     * 批量删除财务支付
     *
     * @param ids 需要删除的财务支付主键
     * @return 结果
     */
    @Override
    public int deleteHqFinPayByIds(Long[] ids) {
        return hqFinPayMapper.deleteHqFinPayByIds(ids);
    }

    /**
     * 删除财务支付信息
     *
     * @param id 财务支付主键
     * @return 结果
     */
    @Override
    public int deleteHqFinPayById(Long id) {
        return hqFinPayMapper.deleteHqFinPayById(id);
    }
}
