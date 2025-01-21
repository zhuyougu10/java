package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AuditAndSettlementDTO;
import lzpu.logistics.hq.domain.dto.SubmitSettlementDTO;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqSettlementReviewMapper;
import lzpu.logistics.hq.domain.HqSettlementReview;
import lzpu.logistics.hq.service.IHqSettlementReviewService;

/**
 * 结算送审Service业务层处理
 *
 * @author lgt
 * @date 2024-12-10
 */
@Service
public class HqSettlementReviewServiceImpl extends ServiceImpl<HqSettlementReviewMapper, HqSettlementReview> implements IHqSettlementReviewService {
    @Autowired
    private HqSettlementReviewMapper hqSettlementReviewMapper;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;

    /**
     * 查询结算送审
     *
     * @param id 结算送审主键
     * @return 结算送审
     */
    @Override
    public HqSettlementReview selectHqSettlementReviewById(Long id) {
        return hqSettlementReviewMapper.selectHqSettlementReviewById(id);
    }

    @Override
    public HqSettlementReview selectHqSettlementReviewByPjtNumber(String pjtNumber) {
        return getOne(new LambdaQueryWrapper<HqSettlementReview>().eq(HqSettlementReview::getPjtNumber, pjtNumber));
    }

    /**
     * 查询结算送审列表
     *
     * @param hqSettlementReview 结算送审
     * @return 结算送审
     */
    @Override
    public List<HqSettlementReview> selectHqSettlementReviewList(HqSettlementReview hqSettlementReview) {
        return hqSettlementReviewMapper.selectHqSettlementReviewList(hqSettlementReview);
    }

    /**
     * 新增结算送审
     *
     * @param dto 结算送审
     * @return 结果
     */
    @Override
    public HqSettlementReview insertHqSettlementReview(SubmitSettlementDTO dto) {
        validateProject(dto.getPjtNumber());
        HqSettlementReview settlementReview = selectHqSettlementReviewByPjtNumber(dto.getPjtNumber());
        if (settlementReview != null) {
            if (settlementReview.getOperatorOrg() != 1) {
                throw new RuntimeException("项目已送审,请勿重复操作");
            }
            BeanUtils.copyProperties(dto, settlementReview);
            settlementReview.setOperatorOrg(0L);
            int i = baseMapper.updateById(settlementReview);
            if (i == 0) {
                throw new RuntimeException("更新失败");
            }
            return settlementReview;
        }
        settlementReview = new HqSettlementReview();
        BeanUtils.copyProperties(dto, settlementReview);
        settlementReview.setOperatorOrg(0L);
        int insert = baseMapper.insert(settlementReview);
        if (insert == 0) {
            throw new RuntimeException("新增失败");
        }
        return settlementReview;
    }

    /**
     * 修改结算送审
     *
     * @param dto 结算送审
     * @return 结果
     */
    @Override
    public HqSettlementReview updateHqSettlementReview(AuditAndSettlementDTO dto) {
        validateProject(dto.getPjtNumber());
        HqSettlementReview settlementReview = selectHqSettlementReviewByPjtNumber(dto.getPjtNumber());
        if (settlementReview == null) {
            throw new RuntimeException("未找到项目,请检查");
        }
        if (settlementReview.getSubmissionStatus() > 1L) {
            throw new RuntimeException("项目审核通过,请勿重复操作");
        }
        if (settlementReview.getOperatorOrg() != 0) {
            throw new RuntimeException("项目未送审");
        }
        BeanUtils.copyProperties(dto, settlementReview);
        settlementReview.setSubmissionStatus(2L);
        settlementReview.setOperatorOrg(0L);
        if (!dto.getUnqualifiedList().isEmpty() && !dto.getUnqualifiedList().contains("0")) {
            settlementReview.setOperatorOrg(1L);
            settlementReview.setSubmissionStatus(1L);
        }
        //todo 推送消息给施工方
        int i = hqSettlementReviewMapper.updateById(settlementReview);
        if (i == 0) {
            throw new RuntimeException("更新失败");
        }
        return settlementReview;
    }

    @Override
    public HqSettlementReview editStatus(String pjtNumber) {
        validateProject(pjtNumber);
        HqSettlementReview settlementReview = selectHqSettlementReviewByPjtNumber(pjtNumber);
        if (settlementReview == null) {
            throw new RuntimeException("未找到项目,请检查");
        }
        if (settlementReview.getSubmissionStatus() == 1) {
            throw new RuntimeException("项目未审核通过,请勿重复操作");
        } else if (settlementReview.getSubmissionStatus() == 2) {
            settlementReview.setSubmissionStatus(3L);
            boolean update = updateById(settlementReview);
            if (!update) {
                throw new RuntimeException("更新失败");
            }
            return settlementReview;
        } else if (settlementReview.getSubmissionStatus() == 3) {
            settlementReview.setSubmissionStatus(4L);
            boolean update = updateById(settlementReview);
            if (!update) {
                throw new RuntimeException("更新失败");
            }
            return settlementReview;
        }
        return null;
    }

    /**
     * 批量删除结算送审
     *
     * @param ids 需要删除的结算送审主键
     * @return 结果
     */
    @Override
    public int deleteHqSettlementReviewByIds(Long[] ids) {
        return hqSettlementReviewMapper.deleteHqSettlementReviewByIds(ids);
    }

    /**
     * 删除结算送审信息
     *
     * @param id 结算送审主键
     * @return 结果
     */
    @Override
    public int deleteHqSettlementReviewById(Long id) {
        return hqSettlementReviewMapper.deleteHqSettlementReviewById(id);
    }

    private void validateProject(String pjtNumber) {
        hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(pjtNumber);
                    setStatus(6L);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }
}
