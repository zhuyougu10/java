package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;
        import lzpu.logistics.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqFileMapper;
import lzpu.logistics.hq.domain.HqFile;
import lzpu.logistics.hq.service.IHqFileService;

/**
 * 常用文件Service业务层处理
 *
 * @author lgt
 * @date 2025-03-04
 */
@Service
public class HqFileServiceImpl extends ServiceImpl<HqFileMapper, HqFile> implements IHqFileService {
    @Autowired
    private HqFileMapper hqFileMapper;

    /**
     * 查询常用文件
     *
     * @param id 常用文件主键
     * @return 常用文件
     */
    @Override
    public HqFile selectHqFileById(Long id) {
        return hqFileMapper.selectHqFileById(id);
    }

    /**
     * 查询常用文件列表
     *
     * @param hqFile 常用文件
     * @return 常用文件
     */
    @Override
    public List<HqFile> selectHqFileList(HqFile hqFile) {
        return hqFileMapper.selectHqFileList(hqFile);
    }

    /**
     * 新增常用文件
     *
     * @param hqFile 常用文件
     * @return 结果
     */
    @Override
    public int insertHqFile(HqFile hqFile) {
                hqFile.setCreateTime(DateUtils.getNowDate());
            return hqFileMapper.insertHqFile(hqFile);
    }

    /**
     * 修改常用文件
     *
     * @param hqFile 常用文件
     * @return 结果
     */
    @Override
    public int updateHqFile(HqFile hqFile) {
                hqFile.setUpdateTime(DateUtils.getNowDate());
        return hqFileMapper.updateHqFile(hqFile);
    }

    /**
     * 批量删除常用文件
     *
     * @param ids 需要删除的常用文件主键
     * @return 结果
     */
    @Override
    public int deleteHqFileByIds(Long[] ids) {
        return hqFileMapper.deleteHqFileByIds(ids);
    }

    /**
     * 删除常用文件信息
     *
     * @param id 常用文件主键
     * @return 结果
     */
    @Override
    public int deleteHqFileById(Long id) {
        return hqFileMapper.deleteHqFileById(id);
    }
}
