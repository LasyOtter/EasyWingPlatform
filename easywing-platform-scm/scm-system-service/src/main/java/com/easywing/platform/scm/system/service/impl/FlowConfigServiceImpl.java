package com.easywing.platform.scm.system.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.system.entity.AuditHis;
import com.easywing.platform.scm.system.entity.FlowConfig;
import com.easywing.platform.scm.system.mapper.FlowConfigMapper;
import com.easywing.platform.scm.system.service.AuditHisService;
import com.easywing.platform.scm.system.service.FlowConfigService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工作流配置 服务实现（Task 87 审批中心 + Task 88 工作流配置）
 * <p>
 * flag 状态机：DRAFT→PUBLISHED→DISABLED；发布校验流程完整性（一级审批人必填）；
 * flowFlag 存版本号（V1/V2...发布时递增）；审批推进 curLevel 并写审批历史。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class FlowConfigServiceImpl extends ServiceImpl<FlowConfigMapper, FlowConfig> implements FlowConfigService {

    public static final String DRAFT = "DRAFT";
    public static final String PUBLISHED = "PUBLISHED";
    public static final String DISABLED = "DISABLED";
    /** AuditHis.AuditFlag 取值：审批实例进行中 / 全通过 / 驳回 */
    public static final String PENDING = "PENDING";

    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    private final AuditHisService auditHisService;

    public FlowConfigServiceImpl(AuditHisService auditHisService) {
        this.auditHisService = auditHisService;
    }

    @Override
    public boolean save(FlowConfig e) {
        validate(e);
        if (!StringUtils.hasText(e.getFlag())) {
            e.setFlag(DRAFT);
        }
        if (e.getCurLevel() == null) {
            e.setCurLevel(0);
        }
        if (e.getAuditStatus() == null) {
            e.setAuditStatus(0);
        }
        if (e.getCreatedOn() == null) {
            e.setCreatedOn(LocalDateTime.now());
        }
        return super.save(e);
    }

    @Override
    public boolean updateById(FlowConfig e) {
        validate(e);
        FlowConfig exist = getById(e.getId());
        if (exist != null && PUBLISHED.equals(exist.getFlag())) {
            // 停用（DISABLED）后可编辑，便于调整审批人/层级后重新发布升版
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已发布流程不可编辑，请先停用");
        }
        e.setUpdatedOn(LocalDateTime.now());
        return super.updateById(e);
    }

    @Override
    public void publish(Integer id) {
        FlowConfig exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        if (PUBLISHED.equals(exist.getFlag())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "流程已发布，如需重新发布请先停用");
        }
        // 草稿或已停用均可发布；已停用重新发布视为一次升版（V1 -> V2 ...）
        if (!StringUtils.hasText(exist.getLevel1User())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "流程完整性校验失败：一级审批人必填");
        }
        if (exist.getLevel() == null || exist.getLevel() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "流程完整性校验失败：审批层级必须大于0");
        }
        String version = exist.getFlowFlag();
        int next = 1;
        if (StringUtils.hasText(version) && version.startsWith("V")) {
            try {
                next = Integer.parseInt(version.substring(1)) + 1;
            } catch (NumberFormatException ignored) {
                next = 1;
            }
        }
        lambdaUpdate()
                .eq(FlowConfig::getId, id)
                .set(FlowConfig::getFlag, PUBLISHED)
                .set(FlowConfig::getFlowFlag, "V" + next)
                .set(FlowConfig::getTotalLevel, exist.getLevel())
                .set(FlowConfig::getCurLevel, 0)
                .set(FlowConfig::getAuditStatus, 0)
                .set(FlowConfig::getUpdatedOn, LocalDateTime.now())
                .update();
    }

    @Override
    public void disable(Integer id) {
        FlowConfig exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        if (DRAFT.equals(exist.getFlag())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "草稿流程无需停用");
        }
        lambdaUpdate()
                .eq(FlowConfig::getId, id)
                .set(FlowConfig::getFlag, DISABLED)
                .set(FlowConfig::getUpdatedOn, LocalDateTime.now())
                .update();
    }

    @Override
    public void approve(Integer id, boolean pass, String opinion, String user) {
        FlowConfig exist = getById(id);
        if (exist == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "流程定义不存在: " + id);
        }
        if (!PUBLISHED.equals(exist.getFlag())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅已发布流程可审批");
        }
        if (exist.getAuditStatus() != null && exist.getAuditStatus() == 1) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "流程已全部通过，无需重复审批");
        }
        if (!pass && !StringUtils.hasText(opinion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回时必须填写审批意见");
        }
        int cur = exist.getCurLevel() == null ? 0 : exist.getCurLevel();
        int total =
                exist.getTotalLevel() == null ? exist.getLevel() == null ? 1 : exist.getLevel() : exist.getTotalLevel();
        Integer newStatus;
        Integer newCur = cur;
        if (pass) {
            newCur = cur + 1;
            newStatus = newCur >= total ? 1 : 0;
        } else {
            newStatus = 2;
        }
        lambdaUpdate()
                .eq(FlowConfig::getId, id)
                .set(FlowConfig::getCurLevel, newCur)
                .set(FlowConfig::getAuditStatus, newStatus)
                .set(FlowConfig::getOpinion, opinion)
                .set(FlowConfig::getUpdatedOn, LocalDateTime.now())
                .update();
        AuditHis his = new AuditHis();
        his.setBsnId(String.valueOf(id));
        his.setAuditFlag(pass ? "APPROVED" : "REJECTED");
        his.setOpinion(opinion);
        his.setCreateBy(StringUtils.hasText(user) ? user : "system");
        his.setCreateDate(LocalDateTime.now());
        his.setPageName("workflow");
        his.setActionName(pass ? "通过" : "驳回");
        auditHisService.save(his);
    }

    @Override
    public FlowConfig startApproval(String flowCode, String bsnId, String bsnType, String user) {
        FlowConfig flow = lambdaQuery()
                .eq(FlowConfig::getName, flowCode)
                .eq(FlowConfig::getFlag, PUBLISHED)
                .one();
        if (flow == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未找到已发布的流程定义: " + flowCode);
        }
        if (flow.getLevel() == null || flow.getLevel() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "流程层级无效: " + flowCode);
        }
        // 已有进行中实例则拒绝重复启动（存在终结记录即视为已结束，可重新发起）
        if (!hasTerminal(bsnId)
                && auditHisService
                        .lambdaQuery()
                        .eq(AuditHis::getBsnId, bsnId)
                        .eq(AuditHis::getAuditFlag, PENDING)
                        .exists()) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "该单据已有进行中的审批: " + bsnId);
        }
        AuditHis his = new AuditHis();
        his.setBsnId(bsnId);
        // 提交不消耗审批层级：curActionId 从 0 起算，每次“通过”+1
        his.setCurActionId(0);
        his.setAuditFlag(PENDING);
        his.setIsFirstStep(true);
        his.setIsLastStep(false);
        // PageName 统一存 flowCode 供 approveBsn 反查流程定义；bsnType 存 Att1 保留业务类型语义
        his.setPageName(flowCode);
        his.setAtt1(bsnType);
        his.setActionName("提交");
        his.setOpinion("提交审批");
        his.setCreateBy(StringUtils.hasText(user) ? user : "system");
        his.setCreateDate(LocalDateTime.now());
        auditHisService.save(his);
        return flow;
    }

    @Override
    public Map<String, Object> approveBsn(String bsnId, boolean pass, String opinion, String user) {
        InstanceState st = instanceState(bsnId);
        if (!st.exists) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "未找到审批实例: " + bsnId);
        }
        if (st.terminal != null) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "审批已终结: " + bsnId);
        }
        if (!pass && !StringUtils.hasText(opinion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回时必须填写审批意见");
        }
        // 按 PageName(=flowCode) 反查流程定义（存量数据回退 Att1）
        String flowCode = st.anchor.getPageName();
        FlowConfig flow = lambdaQuery()
                .eq(FlowConfig::getName, flowCode)
                .eq(FlowConfig::getFlag, PUBLISHED)
                .one();
        if (flow == null && StringUtils.hasText(st.anchor.getAtt1())) {
            flowCode = st.anchor.getAtt1();
            flow = lambdaQuery()
                    .eq(FlowConfig::getName, flowCode)
                    .eq(FlowConfig::getFlag, PUBLISHED)
                    .one();
        }
        if (flow == null || flow.getLevel() == null) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "流程定义无效: " + flowCode);
        }
        int level = flow.getLevel();
        int cur = st.maxCur;
        AuditHis his = new AuditHis();
        his.setBsnId(bsnId);
        his.setPageName(flowCode);
        his.setOpinion(opinion);
        his.setCreateBy(StringUtils.hasText(user) ? user : "system");
        his.setCreateDate(LocalDateTime.now());
        boolean finished;
        if (pass) {
            int newCur = cur + 1;
            finished = newCur >= level;
            his.setCurActionId(newCur);
            his.setAuditFlag(finished ? APPROVED : PENDING);
            his.setIsLastStep(finished);
            his.setActionName("通过");
        } else {
            finished = true;
            // 驳回发生在当前待审级：占用 cur+1 保证审批链序号单调（便于按 CurActionId 稳定排序）
            his.setCurActionId(cur + 1);
            his.setAuditFlag(REJECTED);
            his.setIsLastStep(true);
            his.setActionName("驳回");
        }
        auditHisService.save(his);
        Map<String, Object> result = new HashMap<>();
        result.put("finished", finished);
        result.put("passed", pass);
        result.put("level", level);
        result.put("curLevel", his.getCurActionId());
        return result;
    }

    /**
     * 审批实例状态：按审批链推导，避免依赖秒级 CreateDate 取“最新一条”
     * （同秒写入时排序不稳定，会把旧记录误判为当前状态）。
     */
    private InstanceState instanceState(String bsnId) {
        List<AuditHis> chain = auditHisService
                .lambdaQuery()
                .eq(AuditHis::getBsnId, bsnId)
                .orderByAsc(AuditHis::getCurActionId)
                .orderByAsc(AuditHis::getCreateDate)
                .list();
        InstanceState st = new InstanceState();
        st.exists = !chain.isEmpty();
        if (!st.exists) {
            return st;
        }
        st.anchor = chain.get(0);
        for (AuditHis h : chain) {
            if (h.getCurActionId() != null) {
                st.maxCur = Math.max(st.maxCur, h.getCurActionId());
            }
            if (APPROVED.equals(h.getAuditFlag()) || REJECTED.equals(h.getAuditFlag())) {
                st.terminal = h.getAuditFlag();
            }
        }
        return st;
    }

    /** 单据是否已有终结（通过/驳回）记录 */
    private boolean hasTerminal(String bsnId) {
        return auditHisService
                .lambdaQuery()
                .eq(AuditHis::getBsnId, bsnId)
                .in(AuditHis::getAuditFlag, APPROVED, REJECTED)
                .exists();
    }

    /** 审批实例推导状态 */
    private static final class InstanceState {
        private boolean exists;
        private AuditHis anchor;
        private int maxCur;
        private String terminal;
    }

    private void validate(FlowConfig e) {
        if (!StringUtils.hasText(e.getName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "流程名称必填");
        }
        if (lambdaQuery()
                .eq(FlowConfig::getName, e.getName())
                .ne(e.getId() != null, FlowConfig::getId, e.getId())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "流程名称已存在: " + e.getName());
        }
        if (e.getLevel() != null && e.getLevel() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "审批层级不能为负");
        }
    }
}
