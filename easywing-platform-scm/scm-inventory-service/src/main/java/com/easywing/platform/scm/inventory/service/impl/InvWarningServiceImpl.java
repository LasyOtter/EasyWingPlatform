package com.easywing.platform.scm.inventory.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.inventory.entity.InvWarning;
import com.easywing.platform.scm.inventory.entity.Inventory;
import com.easywing.platform.scm.inventory.entity.MtrCodeSafeInv;
import com.easywing.platform.scm.inventory.mapper.InvWarningMapper;
import com.easywing.platform.scm.inventory.mapper.InventoryMapper;
import com.easywing.platform.scm.inventory.mapper.MtrCodeSafeInvMapper;
import com.easywing.platform.scm.inventory.service.InvWarningService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 库存预警 服务实现（Task 62）
 * <p>
 * 扫描安全库存配置（MTR_MtrCodeSafeInv）与库存（MTR_Inventory）生成缺货预警，
 * 级别按偏离程度分级：库存<安全50%=严重，<80%=警告，其余=提示；
 * 状态存 Status 字段：PENDING -> CONFIRMED -> HANDLED。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class InvWarningServiceImpl extends ServiceImpl<InvWarningMapper, InvWarning> implements InvWarningService {

    /** 缺货预警 */
    private static final String OUT_OF_STOCK = "OUT_OF_STOCK";
    /** 超储预警（最高库存存 MtrCodeSafeInv.Att2） */
    private static final String OVER_STOCK = "OVER_STOCK";
    /** 预警级别 */
    private static final String TIP = "TIP";

    private static final String WARN = "WARN";
    private static final String CRITICAL = "CRITICAL";

    /** 已确认 */
    private static final String CONFIRMED = "CONFIRMED";
    /** 已处理 */
    private static final String HANDLED = "HANDLED";

    private final MtrCodeSafeInvMapper safeInvMapper;
    private final InventoryMapper inventoryMapper;

    public InvWarningServiceImpl(MtrCodeSafeInvMapper safeInvMapper, InventoryMapper inventoryMapper) {
        this.safeInvMapper = safeInvMapper;
        this.inventoryMapper = inventoryMapper;
    }

    @Override
    public int generate() {
        int generated = 0;
        List<MtrCodeSafeInv> safeInvs = safeInvMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<MtrCodeSafeInv>()
                        .eq(MtrCodeSafeInv::getIsEnabled, Boolean.TRUE));
        for (MtrCodeSafeInv safe : safeInvs) {
            List<Inventory> stocks = inventoryMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getMtrCodeId, safe.getMtrCodeId()));
            double currentQty = stocks.stream()
                    .mapToDouble(s -> s.getQuantity() == null ? 0 : s.getQuantity())
                    .sum();

            // ① 缺货预警：低于安全库存
            if (safe.getSafeInvQty() != null
                    && safe.getSafeInvQty() > 0
                    && currentQty < safe.getSafeInvQty()
                    && !hasPending(safe.getMtrCodeId(), OUT_OF_STOCK)) {
                double ratio = currentQty / safe.getSafeInvQty();
                InvWarning w = new InvWarning();
                w.setMtrCodeId(safe.getMtrCodeId());
                w.setWarningType(OUT_OF_STOCK);
                w.setWarningLevel(ratio < 0.5 ? CRITICAL : (ratio < 0.8 ? WARN : TIP));
                w.setCurrentQty(currentQty);
                w.setSafeInvQty(safe.getSafeInvQty());
                w.setStatus(PENDING);
                save(w);
                generated++;
            }

            // ② 超储预警：高于最高库存（最高库存存 Att2 数值扩展列）
            Double maxQty = safe.getAtt2();
            if (maxQty != null && maxQty > 0 && currentQty > maxQty && !hasPending(safe.getMtrCodeId(), OVER_STOCK)) {
                // 超出比例：>1.5 倍严重，>1.2 倍警告，其余提示
                double over = currentQty / maxQty;
                InvWarning w = new InvWarning();
                w.setMtrCodeId(safe.getMtrCodeId());
                w.setWarningType(OVER_STOCK);
                w.setWarningLevel(over > 1.5 ? CRITICAL : (over > 1.2 ? WARN : TIP));
                w.setCurrentQty(currentQty);
                w.setSafeInvQty(maxQty);
                w.setStatus(PENDING);
                save(w);
                generated++;
            }
        }
        return generated;
    }

    /** 该物料指定类型是否已有未处理预警（避免重复生成） */
    private boolean hasPending(String mtrCodeId, String warningType) {
        return lambdaQuery()
                .eq(InvWarning::getMtrCodeId, mtrCodeId)
                .eq(InvWarning::getWarningType, warningType)
                .ne(InvWarning::getStatus, HANDLED)
                .exists();
    }

    @Override
    public void confirm(String id) {
        InvWarning e = getOrThrow(id);
        if (!PENDING.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待处理(PENDING)状态可确认");
        }
        lambdaUpdate()
                .eq(InvWarning::getId, id)
                .set(InvWarning::getStatus, CONFIRMED)
                .update();
    }

    @Override
    public void handle(String id, String method, String desc) {
        if (!StringUtils.hasText(method)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "处理方式(HandleMethod)必填");
        }
        if (!StringUtils.hasText(desc)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "处理说明(HandleDesc)必填");
        }
        InvWarning e = getOrThrow(id);
        if (HANDLED.equals(e.getStatus())) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "预警已处理");
        }
        lambdaUpdate()
                .eq(InvWarning::getId, id)
                .set(InvWarning::getStatus, HANDLED)
                .set(InvWarning::getHandleMethod, method)
                .set(InvWarning::getHandleDesc, desc)
                .set(InvWarning::getHandleDate, LocalDateTime.now())
                .update();
    }

    private InvWarning getOrThrow(String id) {
        InvWarning e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "库存预警不存在: " + id);
        }
        return e;
    }
}
