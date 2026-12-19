package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.SampleCut;
import com.easywing.platform.scm.design.entity.SampleDesignerCheck;
import com.easywing.platform.scm.design.entity.SampleDevelopCheck;
import com.easywing.platform.scm.design.entity.SampleOrder;
import com.easywing.platform.scm.design.entity.SampleOutProcess;
import com.easywing.platform.scm.design.entity.SamplePaper;
import com.easywing.platform.scm.design.entity.SampleTailor;
import com.easywing.platform.scm.design.mapper.DesignLookupMapper;
import com.easywing.platform.scm.design.mapper.SampleCutMapper;
import com.easywing.platform.scm.design.mapper.SampleDesignerCheckMapper;
import com.easywing.platform.scm.design.mapper.SampleDevelopCheckMapper;
import com.easywing.platform.scm.design.mapper.SampleOrderMapper;
import com.easywing.platform.scm.design.mapper.SampleOutProcessMapper;
import com.easywing.platform.scm.design.mapper.SamplePaperMapper;
import com.easywing.platform.scm.design.mapper.SampleTailorMapper;
import com.easywing.platform.scm.design.service.OrderNumGenerator;
import com.easywing.platform.scm.design.service.SampleOrderService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 样品订单（样衣制作指令 / 样衣外发） 服务实现
 * <p>
 * 移植自原 {@code DS/SampleOrderController} 与 {@code DS/SamplePutOutController}：
 * <ol>
 *   <li>同一「设计 + 颜色 + 样板类别」只能有一条（原 checkModel）</li>
 *   <li>**单号自动生成**（原 {@code OrderNum.GetNewOrderNum(样衣工单)}），不由前端传入</li>
 *   <li>**样衣时间自动递增**（原 {@code GetSampleTime(dsId) + 1}），用于同款多次打样排序</li>
 *   <li>状态为「完成」时自动写入完成日期</li>
 * </ol>
 * 原系统 orderNum 是自动生成的，新系统早期实现误将其设为必填，
 * 这里按原逻辑修正为「传入则校验唯一，不传则自动生成」。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleOrderServiceImpl extends ServiceImpl<SampleOrderMapper, SampleOrder> implements SampleOrderService {

    /** 状态：完成 */
    private static final String STATUS_DONE = "完成";

    private final OrderNumGenerator orderNumGenerator;
    private final DesignLookupMapper lookupMapper;
    private final SampleCutMapper sampleCutMapper;
    private final SampleTailorMapper sampleTailorMapper;
    private final SamplePaperMapper samplePaperMapper;
    private final SampleOutProcessMapper sampleOutProcessMapper;
    private final SampleDevelopCheckMapper sampleDevelopCheckMapper;
    private final SampleDesignerCheckMapper sampleDesignerCheckMapper;

    public SampleOrderServiceImpl(
            OrderNumGenerator orderNumGenerator,
            DesignLookupMapper lookupMapper,
            SampleCutMapper sampleCutMapper,
            SampleTailorMapper sampleTailorMapper,
            SamplePaperMapper samplePaperMapper,
            SampleOutProcessMapper sampleOutProcessMapper,
            SampleDevelopCheckMapper sampleDevelopCheckMapper,
            SampleDesignerCheckMapper sampleDesignerCheckMapper) {
        this.orderNumGenerator = orderNumGenerator;
        this.lookupMapper = lookupMapper;
        this.sampleCutMapper = sampleCutMapper;
        this.sampleTailorMapper = sampleTailorMapper;
        this.samplePaperMapper = samplePaperMapper;
        this.sampleOutProcessMapper = sampleOutProcessMapper;
        this.sampleDevelopCheckMapper = sampleDevelopCheckMapper;
        this.sampleDesignerCheckMapper = sampleDesignerCheckMapper;
    }

    // ==================== 校验与自动填充 ====================

    /** 同「设计 + 颜色 + 样板类别」唯一（原 _Add 的 checkModel） */
    private void validateUniqueTriple(SampleOrder e, String selfId) {
        if (!StringUtils.hasText(e.getDsId())
                || !StringUtils.hasText(e.getColorId())
                || !StringUtils.hasText(e.getCategory())) {
            return;
        }
        List<Map<String, Object>> rows =
                lookupMapper.selectSampleOrderUniqueMatches(e.getDsId(), e.getColorId(), e.getCategory());
        for (Map<String, Object> r : rows) {
            String id = String.valueOf(valueOf(r, "id"));
            if (selfId == null || !selfId.equals(id)) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format(
                                "设计款号【%s】，颜色【%s】已存在，样板类别【%s】，不可重复添加！",
                                valueOf(r, "DesignCode"), valueOf(r, "ColorName"), e.getCategory()));
            }
        }
    }

    /** 样衣时间 = 同款已有最大值 + 1（原 GetSampleTime(dsId) + 1） */
    private int nextSampleTime(String dsId) {
        List<SampleOrder> orders = list(new LambdaQueryWrapper<SampleOrder>()
                .select(SampleOrder::getSampleTime)
                .eq(SampleOrder::getDsId, dsId)
                .orderByDesc(SampleOrder::getSampleTime));
        Integer max = orders.isEmpty() ? null : orders.get(0).getSampleTime();
        return (max == null ? 0 : max) + 1;
    }

    /** 大小写无关读取（MySQL 驱动返回 Map 键大小写不保证） */
    private static Object valueOf(Map<String, Object> row, String key) {
        if (row == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> en : row.entrySet()) {
            if (key.equalsIgnoreCase(en.getKey())) {
                return en.getValue();
            }
        }
        return null;
    }

    // ==================== 覆盖 CRUD ====================

    @Override
    public boolean save(SampleOrder entity) {
        validateUniqueTriple(entity, null);

        // 单号：原系统自动生成；若前端显式传入则做唯一校验
        if (!StringUtils.hasText(entity.getOrderNum())) {
            entity.setOrderNum(orderNumGenerator.next(OrderNumGenerator.CAT_SAMPLE_ORDER));
        } else if (lambdaQuery()
                .eq(SampleOrder::getOrderNum, entity.getOrderNum())
                .exists()) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "orderNum已存在: " + entity.getOrderNum());
        }

        // 样衣时间：原系统自动递增，前端传入无效时也回填
        if (entity.getSampleTime() == null || entity.getSampleTime() <= 0) {
            if (StringUtils.hasText(entity.getDsId())) {
                entity.setSampleTime(nextSampleTime(entity.getDsId()));
            }
        }
        if (entity.getSampleTime() != null && entity.getSampleTime() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "sampleTime不可为负");
        }
        if (entity.getSampleNum() != null && entity.getSampleNum() < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "sampleNum不可为负");
        }
        // 状态为完成时自动写完成日期（原 _Add 中的 CompleteDate 赋值）
        if (STATUS_DONE.equals(entity.getStatus()) && entity.getCompleteDate() == null) {
            entity.setCompleteDate(LocalDateTime.now());
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(SampleOrder entity) {
        SampleOrder old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样衣工单不存在: " + entity.getId());
        }
        if (!StringUtils.hasText(entity.getDsId())) {
            entity.setDsId(old.getDsId());
        }
        if (!StringUtils.hasText(entity.getColorId())) {
            entity.setColorId(old.getColorId());
        }
        if (!StringUtils.hasText(entity.getCategory())) {
            entity.setCategory(old.getCategory());
        }
        validateUniqueTriple(entity, old.getId());
        // 状态首次变为完成时补完成日期
        if (STATUS_DONE.equals(entity.getStatus())
                && !STATUS_DONE.equals(old.getStatus())
                && entity.getCompleteDate() == null) {
            entity.setCompleteDate(LocalDateTime.now());
        }
        return super.updateById(entity);
    }

    /** 删除保护（原 SamplePutOut._Del）：任一工序已有记录即禁止删除样衣指令 */
    @Override
    public boolean removeById(java.io.Serializable id) {
        SampleOrder old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样衣工单不存在: " + id);
        }
        String sid = old.getId();
        checkNoChild(
                sampleCutMapper.selectCount(new LambdaQueryWrapper<SampleCut>().eq(SampleCut::getSampleOrderId, sid)),
                "已有样衣剪裁，不能删除样衣指令");
        checkNoChild(
                sampleTailorMapper.selectCount(
                        new LambdaQueryWrapper<SampleTailor>().eq(SampleTailor::getSampleOrderId, sid)),
                "已有样衣缝制，不能删除样衣指令");
        checkNoChild(
                samplePaperMapper.selectCount(
                        new LambdaQueryWrapper<SamplePaper>().eq(SamplePaper::getSampleOrderId, sid)),
                "已有纸样在制作，不能删除样衣指令");
        checkNoChild(
                sampleOutProcessMapper.selectCount(
                        new LambdaQueryWrapper<SampleOutProcess>().eq(SampleOutProcess::getSampleOrderId, sid)),
                "已有纸样在外部加工，不能删除样衣指令");
        checkNoChild(
                sampleDevelopCheckMapper.selectCount(
                        new LambdaQueryWrapper<SampleDevelopCheck>().eq(SampleDevelopCheck::getSampleOrderId, sid)),
                "样衣已在开发评审了，不能删除样衣指令");
        checkNoChild(
                sampleDesignerCheckMapper.selectCount(
                        new LambdaQueryWrapper<SampleDesignerCheck>().eq(SampleDesignerCheck::getSampleOrderId, sid)),
                "设计师在核查，不能删除样衣指令");
        return super.removeById(id);
    }

    private void checkNoChild(long count, String msg) {
        if (count > 0L) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, msg);
        }
    }
}
