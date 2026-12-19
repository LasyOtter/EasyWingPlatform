package com.easywing.platform.scm.system;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.system.entity.AuditHis;
import com.easywing.platform.scm.system.entity.FlowConfig;
import com.easywing.platform.scm.system.service.AuditHisService;
import com.easywing.platform.scm.system.service.FlowConfigService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * SYS_FlowConfig 审批映射端到端测试
 * <p>
 * 直接以 Spring 上下文 + 真实 MySQL（scm 库）验证流程定义状态机与单据级审批实例链：
 * 草稿→发布→启动实例→逐级通过/驳回→审计历史落库；并回归
 * 「startApproval 写 PageName=flowCode、bsnType 存 Att1」的映射语义修复。
 * <p>
 * 测试数据使用 {@code E2E_} 前缀流程与 {@code e2e-} 前缀单据，方法前后自动清理。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@SpringBootTest
class FlowConfigWorkflowE2ETest {

    private static final String FLOW_PREFIX = "E2E_";
    private static final String BSN_PREFIX = "e2e-";
    private static final String USER = "e2e-user";

    @Autowired
    private FlowConfigService flowConfigService;

    @Autowired
    private AuditHisService auditHisService;

    @BeforeEach
    @AfterEach
    void clean() {
        auditHisService.lambdaUpdate().likeRight(AuditHis::getBsnId, BSN_PREFIX).remove();
        flowConfigService
                .lambdaUpdate()
                .likeRight(FlowConfig::getName, FLOW_PREFIX)
                .remove();
    }

    /** 新建一张待发布的流程定义 */
    private FlowConfig newDraft(String code, int level, String level1User) {
        FlowConfig f = new FlowConfig();
        f.setName(FLOW_PREFIX + code);
        f.setDesc("E2E 测试流程");
        f.setLevel(level);
        f.setLevel1User(level1User);
        f.setLevel1Name("一级审批人");
        flowConfigService.save(f);
        return flowConfigService.getById(f.getId());
    }

    /** 审批链按 CurActionId 升序（CreateDate 为秒级精度，同秒写入排序不稳定） */
    private List<AuditHis> history(String bsnId) {
        return auditHisService
                .lambdaQuery()
                .eq(AuditHis::getBsnId, bsnId)
                .orderByAsc(AuditHis::getCurActionId)
                .orderByAsc(AuditHis::getCreateDate)
                .list();
    }

    @Test
    @DisplayName("单级流程：草稿→发布→启动→通过，实例链与状态完整落库")
    void singleLevelApprovalChain() {
        String code = FLOW_PREFIX + "SINGLE";
        FlowConfig draft = newDraft("SINGLE", 1, USER);
        assertEquals("DRAFT", draft.getFlag(), "新建流程默认草稿");
        assertEquals(0, draft.getCurLevel());
        assertEquals(0, draft.getAuditStatus());

        flowConfigService.publish(draft.getId());
        FlowConfig published = flowConfigService.getById(draft.getId());
        assertEquals("PUBLISHED", published.getFlag());
        assertEquals("V1", published.getFlowFlag(), "首次发布版本号应为 V1");
        assertEquals(1, published.getTotalLevel());

        String bsnId = BSN_PREFIX + "single-1";
        FlowConfig started = flowConfigService.startApproval(code, bsnId, "BOM_VERSION", USER);
        assertNotNull(started);
        assertEquals(1, started.getLevel());

        List<AuditHis> afterStart = history(bsnId);
        assertEquals(1, afterStart.size(), "启动应写入一条提交记录");
        AuditHis submit = afterStart.get(0);
        assertEquals("PENDING", submit.getAuditFlag());
        assertEquals(0, submit.getCurActionId(), "提交不消耗审批层级，从 0 起算");
        assertEquals(Boolean.TRUE, submit.getIsFirstStep());
        assertEquals(Boolean.FALSE, submit.getIsLastStep(), "提交不是末级，需审批人通过");
        // 语义回归：PageName 存 flowCode，bsnType 存 Att1
        assertEquals(code, submit.getPageName(), "AuditHis.PageName 必须为 flowCode");
        assertEquals("BOM_VERSION", submit.getAtt1(), "bsnType 应存入 Att1");

        Map<String, Object> result = flowConfigService.approveBsn(bsnId, true, "同意", USER);
        assertEquals(Boolean.TRUE, result.get("finished"));
        assertEquals(Boolean.TRUE, result.get("passed"));
        assertEquals(1, result.get("level"));

        List<AuditHis> afterApprove = history(bsnId);
        assertEquals(2, afterApprove.size());
        AuditHis last = afterApprove.get(1);
        assertEquals("APPROVED", last.getAuditFlag(), "末级通过应置 APPROVED");
        assertEquals(Boolean.TRUE, last.getIsLastStep());
        assertEquals(code, last.getPageName(), "审批记录沿用 flowCode 反查流程定义");

        // 已终结实例不可再次推进
        BizException ended =
                assertThrows(BizException.class, () -> flowConfigService.approveBsn(bsnId, true, null, USER));
        assertTrue(ended.getMessage().contains("审批已终结"));
    }

    @Test
    @DisplayName("两级流程：首级通过保持 PENDING，末级通过才 APPROVED")
    void twoLevelApprovalChain() {
        String code = FLOW_PREFIX + "TWO";
        FlowConfig draft = newDraft("TWO", 2, USER);
        draft.setLevel2User(USER);
        flowConfigService.updateById(draft);
        flowConfigService.publish(draft.getId());

        String bsnId = BSN_PREFIX + "two-1";
        flowConfigService.startApproval(code, bsnId, "PURCHASE_REQUISITION", USER);

        Map<String, Object> first = flowConfigService.approveBsn(bsnId, true, "一级通过", USER);
        assertEquals(Boolean.FALSE, first.get("finished"), "两级流程首级通过未结束");
        assertEquals(1, first.get("curLevel"), "首级通过后已通过层级为 1/2");

        Map<String, Object> second = flowConfigService.approveBsn(bsnId, true, "二级通过", USER);
        assertEquals(Boolean.TRUE, second.get("finished"));

        List<AuditHis> his = history(bsnId);
        assertEquals(3, his.size(), "提交 + 两级通过");
        assertEquals("PENDING", his.get(1).getAuditFlag());
        assertEquals(Boolean.FALSE, his.get(1).getIsLastStep());
        assertEquals("APPROVED", his.get(2).getAuditFlag());
    }

    @Test
    @DisplayName("驳回：必须填写意见，驳回即终结并置 REJECTED")
    void rejectRequiresOpinionAndTerminates() {
        String code = FLOW_PREFIX + "REJECT";
        FlowConfig draft = newDraft("REJECT", 2, USER);
        flowConfigService.publish(draft.getId());

        String bsnId = BSN_PREFIX + "reject-1";
        flowConfigService.startApproval(code, bsnId, "BOM_VERSION", USER);

        BizException noOpinion =
                assertThrows(BizException.class, () -> flowConfigService.approveBsn(bsnId, false, "  ", USER));
        assertTrue(noOpinion.getMessage().contains("驳回时必须填写审批意见"));

        Map<String, Object> result = flowConfigService.approveBsn(bsnId, false, "物料不齐", USER);
        assertEquals(Boolean.TRUE, result.get("finished"));
        assertEquals(Boolean.FALSE, result.get("passed"));

        AuditHis last = history(bsnId).get(1);
        assertEquals("REJECTED", last.getAuditFlag());
        assertEquals(Boolean.TRUE, last.getIsLastStep());
        assertEquals("物料不齐", last.getOpinion());
    }

    @Test
    @DisplayName("重复启动与未发布流程启动均被拒绝")
    void startGuards() {
        String code = FLOW_PREFIX + "GUARD";
        FlowConfig draft = newDraft("GUARD", 1, USER);

        BizException notPublished = assertThrows(
                BizException.class,
                () -> flowConfigService.startApproval(code, BSN_PREFIX + "guard-1", "BOM_VERSION", USER));
        assertTrue(notPublished.getMessage().contains("未找到已发布的流程定义"));

        flowConfigService.publish(draft.getId());
        String bsnId = BSN_PREFIX + "guard-2";
        flowConfigService.startApproval(code, bsnId, "BOM_VERSION", USER);

        BizException duplicated = assertThrows(
                BizException.class, () -> flowConfigService.startApproval(code, bsnId, "BOM_VERSION", USER));
        assertTrue(duplicated.getMessage().contains("已有进行中的审批"));
    }

    @Test
    @DisplayName("发布校验：缺一级审批人或层级<=0 时拒绝发布")
    void publishValidation() {
        FlowConfig noUser = new FlowConfig();
        noUser.setName(FLOW_PREFIX + "NO_USER");
        noUser.setLevel(1);
        flowConfigService.save(noUser);
        BizException e1 = assertThrows(BizException.class, () -> flowConfigService.publish(noUser.getId()));
        assertTrue(e1.getMessage().contains("一级审批人必填"));

        // 层级 0 可在草稿保存，但发布时必须被拒绝（publish 校验 level > 0）
        FlowConfig zeroLevel = new FlowConfig();
        zeroLevel.setName(FLOW_PREFIX + "ZERO");
        zeroLevel.setLevel(0);
        zeroLevel.setLevel1User(USER);
        flowConfigService.save(zeroLevel);
        BizException e0 = assertThrows(BizException.class, () -> flowConfigService.publish(zeroLevel.getId()));
        assertTrue(e0.getMessage().contains("审批层级必须大于0"));
    }

    @Test
    @DisplayName("生命周期：已发布不可编辑；停用后可编辑并重新发布升版 V1→V2→V3")
    void lifecycleGuards() {
        FlowConfig draft = newDraft("LIFECYCLE", 1, USER);
        flowConfigService.publish(draft.getId());
        assertEquals("V1", flowConfigService.getById(draft.getId()).getFlowFlag(), "首次发布 V1");

        // 已发布不可编辑
        FlowConfig edit = flowConfigService.getById(draft.getId());
        edit.setDesc("尝试编辑已发布流程");
        BizException locked = assertThrows(BizException.class, () -> flowConfigService.updateById(edit));
        assertTrue(locked.getMessage().contains("已发布流程不可编辑"));

        // 已发布状态下重复发布应拒绝（需先停用）
        BizException alreadyPublished =
                assertThrows(BizException.class, () -> flowConfigService.publish(draft.getId()));
        assertTrue(alreadyPublished.getMessage().contains("流程已发布"));

        // 停用后可编辑（调整审批人/层级）
        flowConfigService.disable(draft.getId());
        FlowConfig disabled = flowConfigService.getById(draft.getId());
        assertEquals("DISABLED", disabled.getFlag());
        disabled.setDesc("停用后调整说明");
        disabled.setLevel1Name("新审批人");
        flowConfigService.updateById(disabled);
        assertEquals("停用后调整说明", flowConfigService.getById(draft.getId()).getDesc());

        // 重新发布 → V2
        flowConfigService.publish(draft.getId());
        FlowConfig v2 = flowConfigService.getById(draft.getId());
        assertEquals("PUBLISHED", v2.getFlag());
        assertEquals("V2", v2.getFlowFlag(), "停用后重新发布应升版为 V2");
        assertEquals(0, v2.getCurLevel(), "重新发布重置审批进度");
        assertEquals(0, v2.getAuditStatus());

        // 再停用再发布 → V3
        flowConfigService.disable(draft.getId());
        flowConfigService.publish(draft.getId());
        assertEquals("V3", flowConfigService.getById(draft.getId()).getFlowFlag(), "再次停用后发布应升版为 V3");

        // 升版后仍可正常发起并推进审批实例
        String code = FLOW_PREFIX + "LIFECYCLE";
        String bsnId = BSN_PREFIX + "lifecycle-1";
        flowConfigService.startApproval(code, bsnId, "BOM_VERSION", USER);
        Map<String, Object> r = flowConfigService.approveBsn(bsnId, true, "升版后审批通过", USER);
        assertEquals(Boolean.TRUE, r.get("finished"));
        assertEquals("APPROVED", history(bsnId).get(history(bsnId).size() - 1).getAuditFlag());
    }
}
