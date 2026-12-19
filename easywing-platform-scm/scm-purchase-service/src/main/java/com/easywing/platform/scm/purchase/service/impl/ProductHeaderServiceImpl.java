package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.purchase.client.SystemWorkflowClient;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.mapper.ProductHeaderMapper;
import com.easywing.platform.scm.purchase.service.ProductHeaderService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 采购订单 服务实现
 * <p>
 * 覆盖 save，植入款式必填；增加审核通过/驳回状态机（OrderStatus: 1待审核 → 2已审核 / 3已驳回）。
 * <p>
 * 审批记录：审核通过/驳回均写入系统服务 `SYS_AuditHis`（经 {@link SystemWorkflowClient}，
 * BsnId=采购单 Id），保证审批意见、驳回原因、审批人、时间可追溯。
 * 系统服务不可用时仅告警，不阻断状态流转（主单状态为准，记录可后续补）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class ProductHeaderServiceImpl extends ServiceImpl<ProductHeaderMapper, ProductHeader>
        implements ProductHeaderService {

    /** 采购订单审批流程编码（与 SYS_FlowConfig.Name 对应；缺失时降级为本地直写记录） */
    private static final String PRODUCT_ORDER_FLOW = "PRODUCT_ORDER";

    private final SystemWorkflowClient workflowClient;

    public ProductHeaderServiceImpl(SystemWorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @Override
    public boolean save(ProductHeader entity) {
        if (!StringUtils.hasText(entity.getItemSpu())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "款式(ItemSpu)必填");
        }
        if (entity.getOrderStatus() == null) {
            entity.setOrderStatus(1); // 默认待审核
        }
        return super.save(entity);
    }

    @Override
    public void approve(String headId, String approveUser, String opinion) {
        ProductHeader e = getById(headId);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购单不存在: " + headId);
        }
        if (e.getOrderStatus() != null && e.getOrderStatus() != 1) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审核状态可审核");
        }
        e.setOrderStatus(2); // 已审核
        e.setModifyBy(approveUser);
        e.setModifyDate(LocalDateTime.now());
        super.updateById(e);
        // 审批记录：通过（意见可为空）
        recordAudit(headId, true, StringUtils.hasText(opinion) ? opinion : "审核通过", approveUser);
    }

    @Override
    public void reject(String headId, String rejectUser, String reason) {
        ProductHeader e = getById(headId);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "采购单不存在: " + headId);
        }
        if (e.getOrderStatus() != null && e.getOrderStatus() != 1) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审核状态可驳回");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "驳回原因(reason)必填");
        }
        e.setOrderStatus(3); // 已驳回
        e.setModifyBy(rejectUser);
        e.setModifyDate(LocalDateTime.now());
        super.updateById(e);
        // 审批记录：驳回（原因必填，作为意见落库）
        recordAudit(headId, false, reason, rejectUser);
    }

    /**
     * 写审批记录到系统服务 SYS_AuditHis。
     * <p>先尝试按流程编码启动实例；未配置该流程时降级为直接按单据审批（approveBsn 会创建记录）。
     * 系统服务异常仅记录日志，不影响主单状态。
     */
    private void recordAudit(String headId, boolean pass, String opinion, String user) {
        String u = StringUtils.hasText(user) ? user : "system";
        try {
            // 1) 启动实例（该单据已有进行中记录时会返回 409，可忽略继续推进）
            Map<String, Object> start = new HashMap<>();
            start.put("flowCode", PRODUCT_ORDER_FLOW);
            start.put("bsnId", headId);
            start.put("bsnType", "PRODUCT_ORDER");
            start.put("user", u);
            Result<Object> r1 = workflowClient.createInstance(start);
            if (r1 == null || !r1.isSuccess()) {
                log.debug("[ProductHeader] 启动审批实例未成功（可能无该流程定义），直接写审批记录: {}", r1 == null ? "无响应" : r1.getMessage());
            }
            // 2) 推进至终态，写入本次意见
            Map<String, Object> body = new HashMap<>();
            body.put("pass", pass);
            body.put("opinion", opinion);
            body.put("user", u);
            Result<Object> r2 = workflowClient.approveBsn(headId, body);
            if (r2 == null || !r2.isSuccess()) {
                log.warn(
                        "[ProductHeader] 审批记录写入失败 headId={} pass={}: {}",
                        headId,
                        pass,
                        r2 == null ? "无响应" : r2.getMessage());
            }
        } catch (Exception ex) {
            log.warn("[ProductHeader] 审批记录写入异常 headId={}: {}", headId, ex.getMessage());
        }
    }
}
