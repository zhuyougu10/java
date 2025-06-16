package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AuditAndSettlementDTO;
import lzpu.logistics.hq.domain.dto.InternalAuditDTO;
import lzpu.logistics.hq.domain.dto.SubmitSettlementDTO;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.utils.Constants;
import lzpu.logistics.hq.utils.MsgUtil;
import lzpu.logistics.hq.utils.WeChatUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqSettlementReviewMapper;
import lzpu.logistics.hq.domain.HqSettlementReview;
import lzpu.logistics.hq.service.IHqSettlementReviewService;
import lzpu.logistics.hq.event.InternalAuditSubmittedEvent;
import lzpu.logistics.hq.event.SettlementReviewAuditedEvent;
import lzpu.logistics.hq.event.SettlementReviewSubmittedEvent;
import lzpu.logistics.hq.event.SettlementSubmissionStatusChangedEvent;
import org.springframework.context.ApplicationEventPublisher;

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
    @Autowired
    private WeChatUtil weChatUtil;
    @Autowired
    private MsgUtil msgUtil;
    @Autowired
    private ApplicationEventPublisher eventPublisher;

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
            eventPublisher.publishEvent(new SettlementReviewSubmittedEvent(this, settlementReview));
            return settlementReview;
        }
        settlementReview = new HqSettlementReview();
        BeanUtils.copyProperties(dto, settlementReview);
        settlementReview.setOperatorOrg(0L);
        int insert = baseMapper.insert(settlementReview);
        if (insert == 0) {
            throw new RuntimeException("新增失败");
        }
        eventPublisher.publishEvent(new SettlementReviewSubmittedEvent(this, settlementReview));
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
        HqProjects project = validateProject(dto.getPjtNumber());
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
        // 如果没有不合格项，即审核通过
        if (dto.getUnqualifiedList().isEmpty() || dto.getUnqualifiedList().contains("0")) {
        settlementReview.setSubmissionStatus(2L);
        settlementReview.setOperatorOrg(0L);

            // 发送通知给施工方经理
            Long constructionManagerId = project.getConManagerId();
            if (constructionManagerId != null) {
                String title = "结算申请通过通知";
                String message = "您的项目【" + project.getName() + "】结算申请已审核通过，请尽快提交纸质材料。";
                
                // 发送WebSocket消息，用于前端弹窗
                MsgUtil.sendPrivateMessage(String.valueOf(constructionManagerId), Constants.QUEUE_NOTIFY, title, message);
                
                // 发送微信公众号消息
                WeChatUtil.sendTodoMessage(String.valueOf(constructionManagerId), title, message);
            }

        } else { // 如果有不合格项，退回给施工方
            settlementReview.setOperatorOrg(1L);
            settlementReview.setSubmissionStatus(1L);
        }

        int i = hqSettlementReviewMapper.updateById(settlementReview);
        if (i == 0) {
            throw new RuntimeException("更新失败");
        }
        eventPublisher.publishEvent(new SettlementReviewAuditedEvent(this, settlementReview));
        return settlementReview;
    }

    @Override
    public HqSettlementReview editStatus(String pjtNumber) {
        validateProject(pjtNumber);
        HqSettlementReview settlementReview = selectHqSettlementReviewByPjtNumber(pjtNumber);
        if (settlementReview == null) {
            throw new RuntimeException("未找到项目,请检查");
        }

        Long currentStatus = settlementReview.getSubmissionStatus();
        if (currentStatus == 2) {
            // [审核通过] -> [已提交内审]
            settlementReview.setSubmissionStatus(3L);
            settlementReview.setOperatorOrg(2L); // 转交给内审方
        } else if (currentStatus == 4) {
            // [内审完成] -> [已转交纸质材料]
            settlementReview.setSubmissionStatus(5L);
            settlementReview.setOperatorOrg(0L); // 转回给学校方
        } else {
            throw new RuntimeException("项目不处于可操作的状态");
        }
            boolean update = updateById(settlementReview);
            if (!update) {
                throw new RuntimeException("更新失败");
            }
            eventPublisher.publishEvent(new SettlementSubmissionStatusChangedEvent(this, settlementReview));
            return settlementReview;
        }

    @Override
    public HqSettlementReview submitInternalAudit(InternalAuditDTO dto) {
        validateProject(dto.getPjtNumber());
        HqSettlementReview settlementReview = selectHqSettlementReviewByPjtNumber(dto.getPjtNumber());
        if (settlementReview == null) {
            throw new RuntimeException("未找到项目,请检查");
        }
        if (settlementReview.getSubmissionStatus() != 3L) {
            throw new RuntimeException("项目不处于'已提交内审'状态，无法操作");
        }

        BeanUtils.copyProperties(dto, settlementReview);
        settlementReview.setSubmissionStatus(4L); // 状态变为 -> 内审完成
        settlementReview.setOperatorOrg(0L);      // 流程转回学校方

        boolean update = updateById(settlementReview);
        if (!update) {
            throw new RuntimeException("提交内审结果失败");
        }
        eventPublisher.publishEvent(new InternalAuditSubmittedEvent(this, settlementReview));
        return settlementReview;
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

    private HqProjects validateProject(String pjtNumber) {
        return hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(pjtNumber);
                    setStatus(6L);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }
}
