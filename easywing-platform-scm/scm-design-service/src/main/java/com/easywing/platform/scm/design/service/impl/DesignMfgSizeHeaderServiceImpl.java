package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.Design;
import com.easywing.platform.scm.design.entity.DesignMfgSizeHeader;
import com.easywing.platform.scm.design.entity.DesignMfgSizeLine;
import com.easywing.platform.scm.design.entity.DesignMfgTplHeader;
import com.easywing.platform.scm.design.entity.DesignMfgTplMeasureLine;
import com.easywing.platform.scm.design.mapper.DesignLookupMapper;
import com.easywing.platform.scm.design.mapper.DesignMapper;
import com.easywing.platform.scm.design.mapper.DesignMfgSizeHeaderMapper;
import com.easywing.platform.scm.design.mapper.DesignMfgSizeLineMapper;
import com.easywing.platform.scm.design.mapper.DesignMfgTplHeaderMapper;
import com.easywing.platform.scm.design.mapper.DesignMfgTplMeasureLineMapper;
import com.easywing.platform.scm.design.service.DesignMfgSizeHeaderService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 制造尺码头（款号工艺尺寸） 服务实现
 * <p>
 * 移植自原 {@code DS/DesignMfgController}：
 * <ol>
 *   <li>设计款号必须存在（原「找不到设计款号，设计款号【X】！」）</li>
 *   <li>同一设计只能有一条尺码头（原「设计款号【X】已存在，不能重复添加！」）</li>
 *   <li>按品类标准（DsMfgTplId）**复制模板尺寸行**到本款号的尺寸明细——
 *       原实现在事务里先插头、再把 {@code DS_DesignMfgTplMeasureLine}
 *       的每一行复制成 {@code DS_DesignMfgSizeLine}</li>
 * </ol>
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class DesignMfgSizeHeaderServiceImpl extends ServiceImpl<DesignMfgSizeHeaderMapper, DesignMfgSizeHeader>
        implements DesignMfgSizeHeaderService {

    private final DesignMapper designMapper;
    private final DesignLookupMapper designLookupMapper;
    private final DesignMfgSizeLineMapper sizeLineMapper;
    private final DesignMfgTplHeaderMapper tplHeaderMapper;
    private final DesignMfgTplMeasureLineMapper tplMeasureLineMapper;

    public DesignMfgSizeHeaderServiceImpl(
            DesignMapper designMapper,
            DesignLookupMapper designLookupMapper,
            DesignMfgSizeLineMapper sizeLineMapper,
            DesignMfgTplHeaderMapper tplHeaderMapper,
            DesignMfgTplMeasureLineMapper tplMeasureLineMapper) {
        this.designMapper = designMapper;
        this.designLookupMapper = designLookupMapper;
        this.sizeLineMapper = sizeLineMapper;
        this.tplHeaderMapper = tplHeaderMapper;
        this.tplMeasureLineMapper = tplMeasureLineMapper;
    }

    // ==================== 校验 ====================

    /** 设计存在性校验（原以 DesignCode 查，新系统以 DsId 标识，等价） */
    private void validateDesign(DesignMfgSizeHeader e) {
        if (!StringUtils.hasText(e.getDsId())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "dsId必填");
        }
        long n = designMapper.selectCount(new LambdaQueryWrapper<Design>().eq(Design::getId, e.getDsId()));
        if (n == 0L) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到设计款号！");
        }
    }

    /** 同一设计唯一（原 checkModel 查询 DsId） */
    private void validateUnique(DesignMfgSizeHeader e, String selfHeadId) {
        List<DesignMfgSizeHeader> rows = list(new LambdaQueryWrapper<DesignMfgSizeHeader>()
                .select(DesignMfgSizeHeader::getHeadId, DesignMfgSizeHeader::getDsId)
                .eq(DesignMfgSizeHeader::getDsId, e.getDsId()));
        for (DesignMfgSizeHeader r : rows) {
            String headId = r.getHeadId();
            if (selfHeadId == null || !selfHeadId.equals(headId)) {
                throw new BizException(
                        ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("设计款号【%s】已存在，不能重复添加！", designCodeOf(e.getDsId())));
            }
        }
    }

    private String designCodeOf(String dsId) {
        String code = designLookupMapper.selectDesignCodeById(dsId);
        return code == null ? dsId : code;
    }

    // ==================== 模板复制 ====================

    /**
     * 从品类尺寸模板复制尺寸行。
     * <p>原逻辑：模板主表 {@code DS_DesignMfgTplHeader} 取 HeadId，
     * 再取其明细 {@code DS_DesignMfgTplMeasureLine}，逐行复制为
     * {@code DS_DesignMfgSizeLine}（测量部位 + 测量方法 + 排序 + 备注）。
     *
     * @return 复制的行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int copyFromTemplate(String headId, String tplHeadId) {
        if (!StringUtils.hasText(headId)) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "尺码头 HeadId 必填");
        }
        if (!StringUtils.hasText(tplHeadId)) {
            // 原系统此处报「品类标准中未添加款号尺码」
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "品类标准中未添加款号尺码");
        }
        long tplExists = tplHeaderMapper.selectCount(
                new LambdaQueryWrapper<DesignMfgTplHeader>().eq(DesignMfgTplHeader::getHeadId, tplHeadId));
        if (tplExists == 0L) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "尺寸工艺模板中没有数据");
        }
        List<DesignMfgTplMeasureLine> lines = tplMeasureLineMapper.selectList(
                new LambdaQueryWrapper<DesignMfgTplMeasureLine>().eq(DesignMfgTplMeasureLine::getHeadId, tplHeadId));
        if (lines.isEmpty()) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "尺寸工艺模板中没有数据");
        }
        // 覆盖式复制：先清空本尺码头已有明细，避免重复点击造成叠加
        sizeLineMapper.delete(new LambdaQueryWrapper<DesignMfgSizeLine>().eq(DesignMfgSizeLine::getHeadId, headId));
        LocalDateTime now = LocalDateTime.now();
        for (DesignMfgTplMeasureLine l : lines) {
            DesignMfgSizeLine line = new DesignMfgSizeLine();
            line.setLineId(UUID.randomUUID().toString());
            line.setHeadId(headId);
            line.setMeasurePart(l.getMeasurePart());
            line.setMeasureMethod(l.getMeasureMethod());
            line.setRankNo(l.getRankNo());
            line.setRemark(l.getRemark());
            line.setCreateDate(now);
            line.setCreateFrom("模板复制");
            sizeLineMapper.insert(line);
        }
        return lines.size();
    }

    // ==================== 覆盖 CRUD ====================

    @Override
    public boolean save(DesignMfgSizeHeader entity) {
        validateDesign(entity);
        validateUnique(entity, null);
        return super.save(entity);
    }

    @Override
    public boolean updateById(DesignMfgSizeHeader entity) {
        DesignMfgSizeHeader old = getById(entity.getHeadId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        if (!StringUtils.hasText(entity.getDsId())) {
            entity.setDsId(old.getDsId());
        }
        validateDesign(entity);
        validateUnique(entity, old.getHeadId());
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(java.io.Serializable id) {
        DesignMfgSizeHeader old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        // 原 `_Del` 级联删除尺寸明细
        sizeLineMapper.delete(
                new LambdaQueryWrapper<DesignMfgSizeLine>().eq(DesignMfgSizeLine::getHeadId, String.valueOf(id)));
        return super.removeById(id);
    }
}
