package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqCountersign;
import com.baomidou.mybatisplus.extension.service.IService;
import lzpu.logistics.hq.domain.dto.SignDTO;
import lzpu.logistics.hq.domain.dto.StartDTO;

/**
 * 合同会签信息Service接口
 *
 * @author lgt
 * @date 2024-11-26
 */
public interface IHqCountersignService extends IService<HqCountersign> {
    /**
     * 查询合同会签信息
     *
     * @param id 合同会签信息主键
     * @return 合同会签信息
     */
    public HqCountersign selectHqCountersignById(Long id);

    /**
     * 查询合同会签信息列表
     *
     * @param hqCountersign 合同会签信息
     * @return 合同会签信息集合
     */
    public List<HqCountersign> selectHqCountersignList(HqCountersign hqCountersign);

    public HqCountersign selectHqCountersignByPjtNumber(String pjtNumber);

    int parallel(SignDTO signDTO);

    HqCountersign start(StartDTO startDTO);
}
