package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
        import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqPayProcMapper;
import lzpu.logistics.hq.domain.HqPayProc;
import lzpu.logistics.hq.service.IHqPayProcService;

/**
 * 校内支付Service业务层处理
 *
 * @author lgt
 * @date 2024-12-19
 */
@Service
public class HqPayProcServiceImpl extends ServiceImpl<HqPayProcMapper, HqPayProc> implements IHqPayProcService {
    @Autowired
    private HqPayProcMapper hqPayProcMapper;

    /**
     * 查询校内支付
     *
     * @param id 校内支付主键
     * @return 校内支付
     */
    @Override
    public HqPayProc selectHqPayProcById(Long id) {
        return hqPayProcMapper.selectHqPayProcById(id);
    }

    /**
     * 查询校内支付列表
     *
     * @param hqPayProc 校内支付
     * @return 校内支付
     */
    @Override
    public List<HqPayProc> selectHqPayProcList(HqPayProc hqPayProc) {
        return hqPayProcMapper.selectHqPayProcList(hqPayProc);
    }

    /**
     * 新增校内支付
     *
     * @param hqPayProc 校内支付
     * @return 结果
     */
    @Override
    public int insertHqPayProc(HqPayProc hqPayProc) {
                hqPayProc.setCreateTime(DateUtils.getNowDate());
            return hqPayProcMapper.insertHqPayProc(hqPayProc);
    }

    /**
     * 修改校内支付
     *
     * @param hqPayProc 校内支付
     * @return 结果
     */
    @Override
    public int updateHqPayProc(HqPayProc hqPayProc) {
                hqPayProc.setUpdateTime(DateUtils.getNowDate());
        return hqPayProcMapper.updateHqPayProc(hqPayProc);
    }

    /**
     * 批量删除校内支付
     *
     * @param ids 需要删除的校内支付主键
     * @return 结果
     */
    @Override
    public int deleteHqPayProcByIds(Long[] ids) {
        return hqPayProcMapper.deleteHqPayProcByIds(ids);
    }

    /**
     * 删除校内支付信息
     *
     * @param id 校内支付主键
     * @return 结果
     */
    @Override
    public int deleteHqPayProcById(Long id) {
        return hqPayProcMapper.deleteHqPayProcById(id);
    }
}
