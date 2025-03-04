package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqFile;

/**
 * 常用文件Mapper接口
 *
 * @author lgt
 * @date 2025-03-04
 */
public interface HqFileMapper extends BaseMapper<HqFile> {
    /**
     * 查询常用文件
     *
     * @param id 常用文件主键
     * @return 常用文件
     */
    public HqFile selectHqFileById(Long id);

    /**
     * 查询常用文件列表
     *
     * @param hqFile 常用文件
     * @return 常用文件集合
     */
    public List<HqFile> selectHqFileList(HqFile hqFile);

    /**
     * 新增常用文件
     *
     * @param hqFile 常用文件
     * @return 结果
     */
    public int insertHqFile(HqFile hqFile);

    /**
     * 修改常用文件
     *
     * @param hqFile 常用文件
     * @return 结果
     */
    public int updateHqFile(HqFile hqFile);

    /**
     * 删除常用文件
     *
     * @param id 常用文件主键
     * @return 结果
     */
    public int deleteHqFileById(Long id);

    /**
     * 批量删除常用文件
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqFileByIds(Long[] ids);
}
