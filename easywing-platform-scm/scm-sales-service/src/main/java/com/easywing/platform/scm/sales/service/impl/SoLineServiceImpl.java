package com.easywing.platform.scm.sales.service.impl;

import static com.easywing.platform.scm.common.constant.ScmStatus.*;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.sales.entity.SoHeader;
import com.easywing.platform.scm.sales.entity.SoLine;
import com.easywing.platform.scm.sales.mapper.SoHeaderMapper;
import com.easywing.platform.scm.sales.mapper.SoLineMapper;
import com.easywing.platform.scm.sales.service.SoLineService;
import java.io.Serializable;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 销售订单明细 服务实现（Task 71）
 * <p>
 * HeadId/ItemSkcId/ColorId/SizeId必填，Qty/UnitPrice为正数，Amount=Qty×UnitPrice系统计算；
 * 同订单颜色+尺码组合不得重复；非草稿订单明细锁定；
 * 保存/更新/删除后自动回写订单头 TotalQty/TotalAmount。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SoLineServiceImpl extends ServiceImpl<SoLineMapper, SoLine> implements SoLineService {

    private final SoHeaderMapper headerMapper;

    public SoLineServiceImpl(SoHeaderMapper headerMapper) {
        this.headerMapper = headerMapper;
    }

    @Override
    public boolean save(SoLine entity) {
        validate(entity, false);
        checkHeaderEditable(entity.getHeadId());
        entity.setAmount(entity.getQty() * entity.getUnitPrice());
        boolean ok = super.save(entity);
        recalcHead(entity.getHeadId());
        return ok;
    }

    @Override
    public boolean updateById(SoLine entity) {
        validate(entity, true);
        checkHeaderEditable(entity.getHeadId());
        entity.setAmount(entity.getQty() * entity.getUnitPrice());
        boolean ok = super.updateById(entity);
        recalcHead(entity.getHeadId());
        return ok;
    }

    @Override
    public boolean removeById(Serializable id) {
        SoLine line = getById(id);
        if (line == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "销售订单明细不存在: " + id);
        }
        checkHeaderEditable(line.getHeadId());
        boolean ok = super.removeById(id);
        recalcHead(line.getHeadId());
        return ok;
    }

    private void validate(SoLine e, boolean excludeSelf) {
        if (!StringUtils.hasText(e.getHeadId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "订单头(HeadId)必填");
        }
        if (!StringUtils.hasText(e.getItemSkcId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "SKC(ItemSkcId)必填");
        }
        if (!StringUtils.hasText(e.getColorId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "颜色(ColorId)必填");
        }
        if (!StringUtils.hasText(e.getSizeId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "尺码(SizeId)必填");
        }
        if (e.getQty() == null || e.getQty() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "数量(Qty)必须为正数");
        }
        if (e.getUnitPrice() == null || e.getUnitPrice() <= 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "单价(UnitPrice)必须为正数");
        }
        // 同一订单颜色+尺码组合不得重复
        var q = lambdaQuery()
                .eq(SoLine::getHeadId, e.getHeadId())
                .eq(SoLine::getColorId, e.getColorId())
                .eq(SoLine::getSizeId, e.getSizeId());
        if (excludeSelf && StringUtils.hasText(e.getLineId())) {
            q.ne(SoLine::getLineId, e.getLineId());
        }
        if (q.exists()) {
            throw new BizException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS, "该订单下颜色+尺码组合已存在: " + e.getColorId() + "/" + e.getSizeId());
        }
    }

    /** 非草稿订单明细锁定 */
    private void checkHeaderEditable(String headId) {
        if (!StringUtils.hasText(headId)) {
            return;
        }
        SoHeader header = headerMapper.selectById(headId);
        if (header != null && !DRAFT.equals(header.getOrderStatus())) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "非草稿订单明细不可编辑");
        }
    }

    /** 回写订单头汇总：TotalQty=ΣQty，TotalAmount=ΣAmount */
    private void recalcHead(String headId) {
        if (!StringUtils.hasText(headId)) {
            return;
        }
        List<SoLine> lines = lambdaQuery().eq(SoLine::getHeadId, headId).list();
        double totalQty = lines.stream()
                .mapToDouble(l -> l.getQty() == null ? 0 : l.getQty())
                .sum();
        double totalAmount = lines.stream()
                .mapToDouble(l -> l.getAmount() == null ? 0 : l.getAmount())
                .sum();
        SoHeader header = new SoHeader();
        header.setHeadId(headId);
        header.setTotalQty(totalQty);
        header.setTotalAmount(totalAmount);
        headerMapper.updateById(header);
    }
}
