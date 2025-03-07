package lzpu.logistics.hq.service;

import java.util.List;
import lzpu.logistics.hq.domain.HqFile;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 常用文件Service接口
 *
 * @author lgt
 * @date 2025-03-04
 */
public interface IHqFileService extends IService<HqFile> {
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
     * 批量删除常用文件
     *
     * @param ids 需要删除的常用文件主键集合
     * @return 结果
     */
    public int deleteHqFileByIds(Long[] ids);

    /**
     * 删除常用文件信息
     *
     * @param id 常用文件主键
     * @return 结果
     */
    public int deleteHqFileById(Long id);
}
