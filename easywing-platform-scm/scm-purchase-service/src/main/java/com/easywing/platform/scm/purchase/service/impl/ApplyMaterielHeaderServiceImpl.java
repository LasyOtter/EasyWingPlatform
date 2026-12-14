package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.constant.HttpHeaders;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.SystemWorkflowClient;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielHeader;
import com.easywing.platform.scm.purchase.entity.ApplyMaterielLine;
import com.easywing.platform.scm.purchase.mapper.ApplyMaterielHeaderMapper;
import com.easywing.platform.scm.purchase.service.ApplyMaterielHeaderService;
import com.easywing.platform.scm.purchase.service.ApplyMaterielLineService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

/**
 * 采购申请/询价 服务实现
 * <p>
 * 覆盖 CRUD，植入申请单号唯一、关联设计必填、审批状态机（草稿→待审批→已审批/已驳回）
 * 与询价状态机（草稿→询价中→已报价→已关闭）。状态存 Att4（表无 Status 列）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class ApplyMaterielHeaderServiceImpl extends ServiceImpl<ApplyMaterielHeaderMapper, ApplyMaterielHeader>
        implements ApplyMaterielHeaderService {

    /** 询价中 */
    private static final String INQUIRING = "INQUIRING";
    /** 已报价 */
    private static final String QUOTED = "QUOTED";
    /** 已关闭 */
    private static final String CLOSED = "CLOSED";
    /** 询价单类别 */
    private static final String CATEGORY_INQUIRY = "INQUIRY";
    /** 采购申请审批流程编码（=SYS_FlowConfig.Name） */
    private static final String PURCHASE_REQUISITION_FLOW = "PURCHASE_REQUISITION";

    private final ApplyMaterielLineService lineService;
    private final SystemWorkflowClient workflowClient;

    public ApplyMaterielHeaderServiceImpl(ApplyMaterielLineService lineService,
                                          SystemWorkflowClient workflowClient) {
        this.lineService = lineService;
        this.workflowClient = workflowClient;
    }

    /** 当前状态（Att4） */
    private String status(ApplyMaterielHeader e) {
        return e.getAtt4();
    }

    @Override
    public boolean save(ApplyMaterielHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        if (!StringUtils.hasText(entity.getAtt4())) {
            entity.setAtt4(DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(ApplyMaterielHeader entity) {
        ApplyMaterielHeader old = getById(entity.getHeadId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + entity.getHeadId());
        }
        String s = status(old);
        if (!DRAFT.equals(s) && !REJECTED.equals(s)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅草稿或已驳回的申请单可编辑");
        }
        validateOrderNum(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        ApplyMaterielHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + id);
        }
        String s = status(old);
        if (!DRAFT.equals(s) && !REJECTED.equals(s)) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "仅草稿或已驳回的申请单可删除");
        }
        // 级联删除明细
        lineService.remove(new LambdaQueryWrapper<ApplyMaterielLine>()
                .eq(ApplyMaterielLine::getHeadId, old.getHeadId()));
        return super.removeById(id);
    }

    private void validateRequired(ApplyMaterielHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "申请单号(OrderNum)必填");
        }
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DsId)必填");
        }
    }

    /** 申请单号唯一（排除自身） */
    private void validateOrderNum(ApplyMaterielHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<ApplyMaterielHeader> q = new LambdaQueryWrapper<>();
        q.eq(ApplyMaterielHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(ApplyMaterielHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "申请单号已存在: " + e.getOrderNum());
        }
    }

    @Override
    public void submit(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + id);
        }
        if (!DRAFT.equals(status(e)) && !REJECTED.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿或已驳回的申请单可提交");
        }
        // 提交校验：至少一条明细、数量>0、需求日期不早于当前日期
        var lines = lineService.list(new LambdaQueryWrapper<ApplyMaterielLine>()
                .eq(ApplyMaterielLine::getHeadId, id));
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "申请单至少包含一条明细方可提交");
        }
        for (ApplyMaterielLine l : lines) {
            if (l.getReqQty() == null || l.getReqQty() <= 0) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "明细申请数量(ReqQty)必须大于0");
            }
            if (l.getReqStorageDate() != null && l.getReqStorageDate().isBefore(LocalDateTime.now())) {
                throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "需求入库日期不得早于当前日期");
            }
        }
        e.setAtt4(PENDING);
        super.updateById(e);
        // 启动 SYS_FlowConfig 审批实例（复用 AuditHis）；失败抛错
        Map<String, Object> req = new HashMap<>();
        req.put("flowCode", PURCHASE_REQUISITION_FLOW);
        req.put("bsnId", id);
        req.put("bsnType", PURCHASE_REQUISITION_FLOW);
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.createInstance(req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "启动审批实例失败: " + remote.getMessage());
        }
    }

    @Override
    public void approve(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + id);
        }
        if (!PENDING.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审批的申请单可通过");
        }
        // 推进 SYS_FlowConfig 审批；全通过（finished&&passed）才本地 APPROVED，中间级保持 PENDING
        Map<String, Object> req = new HashMap<>();
        req.put("pass", true);
        req.put("opinion", "审批通过");
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.approveBsn(id, req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批推进失败: " + remote.getMessage());
        }
        boolean finished = false;
        boolean passed = false;
        if (remote.getData() instanceof Map<?, ?> d) {
            finished = Boolean.TRUE.equals(d.get("finished"));
            passed = Boolean.TRUE.equals(d.get("passed"));
        }
        if (!finished) {
            return;
        }
        if (!passed) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批未通过");
        }
        e.setAtt4(APPROVED);
        super.updateById(e);
    }

    @Override
    public void reject(String id, String opinion) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + id);
        }
        if (!PENDING.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审批的申请单可驳回");
        }
        if (!StringUtils.hasText(opinion)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回意见必填");
        }
        Map<String, Object> req = new HashMap<>();
        req.put("pass", false);
        req.put("opinion", opinion);
        req.put("user", currentUser());
        Result<Object> remote = workflowClient.approveBsn(id, req);
        if (!remote.isSuccess()) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "审批驳回失败: " + remote.getMessage());
        }
        e.setAtt4(REJECTED);
        e.setAtt5(opinion);
        super.updateById(e);
    }

    /** 当前操作用户（取 X-User-Id header，与 ScmMetaObjectHandler 同款；无则 "system" 兜底） */
    private String currentUser() {
        try {
            Object attrs = RequestContextHolder.getRequestAttributes();
            if (attrs instanceof ServletRequestAttributes attr) {
                String uid = attr.getRequest().getHeader(HttpHeaders.X_USER_ID);
                if (StringUtils.hasText(uid)) return uid;
            }
        } catch (Throwable ignored) {
        }
        return "system";
    }

    @Override
    public void withdraw(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "申请单不存在: " + id);
        }
        if (!PENDING.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审批的申请单可撤回");
        }
        e.setAtt4(DRAFT);
        super.updateById(e);
    }

    /** 询价单校验 */
    private void validateInquiry(ApplyMaterielHeader e) {
        if (!CATEGORY_INQUIRY.equals(e.getOrderCatagory())) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "仅询价单(OrderCatagory=INQUIRY)支持该操作");
        }
    }

    @Override
    public void inquiryIssue(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        validateInquiry(e);
        if (!DRAFT.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿询价单可发出");
        }
        // 未选择供应商或未登记报价前不可进入比价环节，发出时要求已有明细
        if (lineService.count(new LambdaQueryWrapper<ApplyMaterielLine>()
                .eq(ApplyMaterielLine::getHeadId, id)) == 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "询价单至少包含一条询价明细方可发出");
        }
        e.setAtt4(INQUIRING);
        super.updateById(e);
    }

    @Override
    public void inquiryQuote(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        validateInquiry(e);
        if (!INQUIRING.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅询价中的询价单可登记报价");
        }
        e.setAtt4(QUOTED);
        super.updateById(e);
    }

    @Override
    public void inquiryClose(String id) {
        ApplyMaterielHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "询价单不存在: " + id);
        }
        validateInquiry(e);
        if (CLOSED.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "询价单已关闭");
        }
        if (!QUOTED.equals(status(e)) && !INQUIRING.equals(status(e))) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅询价中或已报价的询价单可关闭");
        }
        e.setAtt4(CLOSED);
        super.updateById(e);
    }
}
