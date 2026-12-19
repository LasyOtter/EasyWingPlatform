package com.easywing.platform.scm.production.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.production.entity.StorageReturnHeader;
import com.easywing.platform.scm.production.entity.StorageReturnLine;
import com.easywing.platform.scm.production.mapper.StorageReturnHeaderMapper;
import com.easywing.platform.scm.production.service.StorageReturnHeaderService;
import com.easywing.platform.scm.production.service.StorageReturnLineService;
import java.io.Serializable;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 退货入库 服务实现（Task 53）
 * <p>
 * 状态机存 Att4：DRAFT(草稿) -> PENDING(待审核) -> OUTBOUNDED(已出库) -> COMPLETED(已完成)。
 * 退货单号唯一；出库/完成后锁定编辑与删除。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class StorageReturnHeaderServiceImpl extends ServiceImpl<StorageReturnHeaderMapper, StorageReturnHeader>
        implements StorageReturnHeaderService {

    /** 已出库 */
    private static final String OUTBOUNDED = "OUTBOUNDED";

    private final StorageReturnLineService lineService;

    public StorageReturnHeaderServiceImpl(StorageReturnLineService lineService) {
        this.lineService = lineService;
    }

    @Override
    public boolean save(StorageReturnHeader entity) {
        validateRequired(entity);
        validateOrderNum(entity);
        if (!StringUtils.hasText(entity.getAtt4())) {
            entity.setAtt4(DRAFT);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(StorageReturnHeader entity) {
        validateOrderNum(entity);
        StorageReturnHeader old = getById(entity.getHeadId());
        if (old != null && locked(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已出库退货单不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        StorageReturnHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货入库单不存在: " + id);
        }
        if (locked(old.getAtt4())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已出库退货单不可删除");
        }
        return super.removeById(id);
    }

    @Override
    public void submit(String id) {
        StorageReturnHeader e = getOrThrow(id);
        if (!DRAFT.equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅草稿(DRAFT)状态可提交");
        }
        List<StorageReturnLine> lines =
                lineService.lambdaQuery().eq(StorageReturnLine::getHeadId, id).list();
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货单无明细行，不可提交");
        }
        double total = lines.stream()
                .mapToDouble(l -> l.getQtyTotal() == null ? 0 : l.getQtyTotal())
                .sum();
        if (total <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "退货数量合计必须大于0");
        }
        // 库存联动：提交时校验出库仓库存量——InventoryClient（/api/v1/inventory/stocks）已就绪，待行物料编码映射后逐行校验
        lambdaUpdate()
                .eq(StorageReturnHeader::getHeadId, id)
                .set(StorageReturnHeader::getAtt4, PENDING)
                .update();
    }

    @Override
    public void audit(String id) {
        StorageReturnHeader e = getOrThrow(id);
        if (!PENDING.equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待审核(PENDING)状态可审核");
        }
        lambdaUpdate()
                .eq(StorageReturnHeader::getHeadId, id)
                .set(StorageReturnHeader::getAtt4, OUTBOUNDED)
                .update();
        // 库存联动：审核通过生成出库单——库存服务暂无出库单端点，待出库单模型落地后经 InventoryClient 接线
    }

    @Override
    public void outbound(String id) {
        StorageReturnHeader e = getOrThrow(id);
        if (!OUTBOUNDED.equals(e.getAtt4())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅已出库(OUTBOUNDED)状态可完成");
        }
        lambdaUpdate()
                .eq(StorageReturnHeader::getHeadId, id)
                .set(StorageReturnHeader::getAtt4, COMPLETED)
                .update();
        // 库存联动：出库完成回写库存（PUT /api/v1/inventory/stocks/{id}）——InventoryClient 已就绪，待行物料与库存 Id 映射后接线
    }

    private void validateRequired(StorageReturnHeader e) {
        if (!StringUtils.hasText(e.getPdcReserveStorageId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "入库单(PdcReserveStorageId)必填");
        }
        if (!StringUtils.hasText(e.getOrderNum())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "退货单号(OrderNum)必填");
        }
    }

    /** 退货单号唯一（排除自身） */
    private void validateOrderNum(StorageReturnHeader e) {
        if (!StringUtils.hasText(e.getOrderNum())) {
            return;
        }
        LambdaQueryWrapper<StorageReturnHeader> q = new LambdaQueryWrapper<>();
        q.eq(StorageReturnHeader::getOrderNum, e.getOrderNum());
        if (StringUtils.hasText(e.getHeadId())) {
            q.ne(StorageReturnHeader::getHeadId, e.getHeadId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "退货单号已存在: " + e.getOrderNum());
        }
    }

    /** 出库后（OUTBOUNDED/COMPLETED）锁定 */
    private boolean locked(String att4) {
        return OUTBOUNDED.equals(att4) || COMPLETED.equals(att4);
    }

    private StorageReturnHeader getOrThrow(String id) {
        StorageReturnHeader e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "退货入库单不存在: " + id);
        }
        return e;
    }
}
