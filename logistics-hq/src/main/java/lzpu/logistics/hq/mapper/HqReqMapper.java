package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqReq;

/**
 * 请款Mapper接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface HqReqMapper extends BaseMapper<HqReq> {
    /**
     * 查询请款
     *
     * @param id 请款主键
     * @return 请款
     */
    public HqReq selectHqReqById(Long id);

    /**
     * 查询请款列表
     *
     * @param hqReq 请款
     * @return 请款集合
     */
    public List<HqReq> selectHqReqList(HqReq hqReq);

    /**
     * 新增请款
     *
     * @param hqReq 请款
     * @return 结果
     */
    public int insertHqReq(HqReq hqReq);

    /**
     * 修改请款
     *
     * @param hqReq 请款
     * @return 结果
     */
    public int updateHqReq(HqReq hqReq);

    /**
     * 删除请款
     *
     * @param id 请款主键
     * @return 结果
     */
    public int deleteHqReqById(Long id);

    /**
     * 批量删除请款
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqReqByIds(Long[] ids);
}
