package com.easywing.platform.scm.purchase.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.purchase.entity.ProductHeader;
import com.easywing.platform.scm.purchase.entity.Vendor;
import com.easywing.platform.scm.purchase.mapper.ProductHeaderMapper;
import com.easywing.platform.scm.purchase.mapper.VendorMapper;
import com.easywing.platform.scm.purchase.service.VendorService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 供应商管理 服务实现
 * <p>
 * 覆盖 CRUD，植入供应商编码唯一、必填校验与启用/停用状态机。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class VendorServiceImpl extends ServiceImpl<VendorMapper, Vendor> implements VendorService {

    private final ProductHeaderMapper productHeaderMapper;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public VendorServiceImpl(ProductHeaderMapper productHeaderMapper,
                             org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.productHeaderMapper = productHeaderMapper;
        this.jdbcTemplate = jdbcTemplate;
    }

    /** 必填：名称、类别、类型 */
    private void validateRequired(Vendor e) {
        if (!StringUtils.hasText(e.getVdName())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商名称(VdName)必填");
        }
        if (!StringUtils.hasText(e.getVdCategory())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商类别(VdCategory)必填");
        }
        if (!StringUtils.hasText(e.getVdType())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "供应商类型(VdType)必填");
        }
    }

    /** 供应商编码唯一（排除自身） */
    private void validateCode(Vendor e) {
        if (!StringUtils.hasText(e.getVdCodeOld())) {
            return;
        }
        LambdaQueryWrapper<Vendor> q = new LambdaQueryWrapper<>();
        q.eq(Vendor::getVdCodeOld, e.getVdCodeOld());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Vendor::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "供应商编码已存在: " + e.getVdCodeOld());
        }
    }

    @Override
    public boolean save(Vendor entity) {
        validateRequired(entity);
        validateCode(entity);
        if (entity.getIsEnabled() == null) {
            entity.setIsEnabled(Boolean.TRUE);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Vendor entity) {
        if (getById(entity.getId()) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + entity.getId());
        }
        validateCode(entity);
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        if (getById(id) == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        // 删除保护：存在关联采购订单时禁止删除（本地查询 PO_ProductHeader）
        long orderCount = productHeaderMapper.selectCount(
                new LambdaQueryWrapper<ProductHeader>().eq(ProductHeader::getPoVdId, id));
        if (orderCount > 0) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "存在关联采购订单，禁止删除供应商");
        }
        return super.removeById(id);
    }

    @Override
    public void disable(String id) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        e.setIsEnabled(Boolean.FALSE);
        super.updateById(e);
    }

    @Override
    public void enable(String id) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        e.setIsEnabled(Boolean.TRUE);
        super.updateById(e);
    }

    @Override
    public void updateQualifications(String id, Vendor qual) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        if (qual == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "资质信息(qual)必填");
        }
        // 只更新资质相关字段，不覆盖基础档案
        e.setBsnLicenseCode(qual.getBsnLicenseCode());
        e.setCorporate(qual.getCorporate());
        e.setRegisteredCapital(qual.getRegisteredCapital());
        e.setBsnRange(qual.getBsnRange());
        e.setLicenseExpireDate(qual.getLicenseExpireDate());
        e.setMthSettleType(qual.getMthSettleType());
        e.setFncTaxPoint(qual.getFncTaxPoint());
        e.setFncTaxPointDesc(qual.getFncTaxPointDesc());
        e.setBeginKaiPiaoDate(qual.getBeginKaiPiaoDate());
        e.setBeginYueJieDate(qual.getBeginYueJieDate());
        e.setFncBankName1(qual.getFncBankName1());
        e.setFncBankAccountName1(qual.getFncBankAccountName1());
        e.setFncBankAccount1(qual.getFncBankAccount1());
        e.setFncBankName2(qual.getFncBankName2());
        e.setFncBankAccountName2(qual.getFncBankAccountName2());
        e.setFncBankAccount2(qual.getFncBankAccount2());
        e.setFncVdName(qual.getFncVdName());
        super.updateById(e);
    }

    @Override
    public QualificationStatus getQualificationStatus(String id) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        java.util.List<String> missing = new java.util.ArrayList<>();
        if (!StringUtils.hasText(e.getBsnLicenseCode())) missing.add("BsnLicenseCode");
        if (!StringUtils.hasText(e.getCorporate())) missing.add("Corporate");
        if (!StringUtils.hasText(e.getBsnRange())) missing.add("BsnRange");
        if (!StringUtils.hasText(e.getMthSettleType())) missing.add("MthSettleType");
        if (e.getFncTaxPoint() == null) missing.add("FncTaxPoint");
        if (!StringUtils.hasText(e.getFncBankName1())) missing.add("FncBankName1");
        if (!StringUtils.hasText(e.getFncBankAccountName1())) missing.add("FncBankAccountName1");
        if (!StringUtils.hasText(e.getFncBankAccount1())) missing.add("FncBankAccount1");
        // 已过期判定：资质到期日在今天之前（LicenseExpireDate 为空时不参与判定）
        if (e.getLicenseExpireDate() != null
                && e.getLicenseExpireDate().toLocalDate().isBefore(java.time.LocalDate.now())) {
            return new QualificationStatus(QualificationStatus.EXPIRED, missing);
        }
        if (!missing.isEmpty()) {
            return new QualificationStatus(QualificationStatus.INCOMPLETE, missing);
        }
        return new QualificationStatus(QualificationStatus.VALID, missing);
    }

    // ==================== 产能 / 质检代码（原 PDC 三页） ====================

    @Override
    public void updateCapacity(String id, Integer mthCapacityAvg, Integer dayCapacityAvg,
                               Double dayCapacityAvgUpRatio) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        // 原 VdCapacityDay/_Edit 显式校验：产能上浮比例不可为负
        if (dayCapacityAvgUpRatio != null && dayCapacityAvgUpRatio < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "产能上浮比例不可为负");
        }
        if (mthCapacityAvg != null && mthCapacityAvg < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "月均产能不可为负");
        }
        if (dayCapacityAvg != null && dayCapacityAvg < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "日均产能不可为负");
        }
        e.setMthCapacityAvg(mthCapacityAvg);
        e.setDayCapacityAvg(dayCapacityAvg);
        e.setDayCapacityAvgUpRatio(dayCapacityAvgUpRatio);
        updateById(e);
    }

    @Override
    public void updateQcCode(String id, String qcNo, String qcCode) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "供应商不存在: " + id);
        }
        // 原 VdQcCode/_Edit：检验号代号全局唯一
        if (StringUtils.hasText(qcCode)) {
            boolean dup = lambdaQuery()
                    .eq(Vendor::getQcCode, qcCode)
                    .ne(Vendor::getId, id)
                    .exists();
            if (dup) {
                throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS,
                        String.format("检验号代号【%s】已存在，不能重复添加！", qcCode));
            }
        }
        e.setQcNo(qcNo);
        e.setQcCode(qcCode);
        updateById(e);
    }

    @Override
    public void updateMonthlyPoLimit(String id, Integer limit, Double upRatio, String remark, boolean batchEdit) {
        Vendor e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "找不到数据！");
        }
        if (limit != null && limit < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "采购限额（元/月）不可为负");
        }
        if (upRatio != null && upRatio < 0) {
            throw new BizException(ErrorCode.BUSINESS_RULE_VIOLATION, "上浮比例（%）不可为负");
        }
        String nextRemark = remark == null ? null : remark.trim();
        if (batchEdit && !org.springframework.util.StringUtils.hasText(nextRemark)) {
            nextRemark = e.getMthCapacityAvgOfMtrPoAmtRemark();
        }
        e.setMthCapacityAvgOfMtrPoAmt(limit);
        e.setMthCapacityAvgOfMtrPoAmtUpRatio(upRatio);
        e.setMthCapacityAvgOfMtrPoAmtRemark(nextRemark);
        updateById(e);
    }

    // ==================== 供应商档案三视图（原 FNC/VD） ====================

    /**
     * 按类型名称解析出供应商类型编码集合。
     * <p>原系统 {@code CHARINDEX(@VdType, AttVal1) > 0} 是模糊匹配，
     * 这里等价实现：在公共数据表里找类型名命中且属于明细行的记录，
     * 取其 {@code Code} 作为供应商 VdType 的候选值。
     */
    private java.util.List<String> resolveVdTypeIds(String vdTypeName) {
        if (!org.springframework.util.StringUtils.hasText(vdTypeName)) {
            return java.util.List.of();
        }
        // 明细行 = HeadCode 非空；AttVal1 里含类型名的都算命中（与原模糊匹配一致）
        return jdbcTemplate.queryForList("""
                SELECT Code FROM BASE_ComDataHeader
                WHERE HeadCode IS NOT NULL AND HeadCode <> ''
                  AND Code IS NOT NULL AND Code <> ''
                  AND (Name LIKE ? OR IFNULL(AttVal1,'') LIKE ?)
                """, String.class, "%" + vdTypeName + "%", "%" + vdTypeName + "%");
    }

    @Override
    public com.easywing.platform.scm.common.api.PageResult<java.util.Map<String, Object>> pageByPageType(
            String vdTypeName, String keyword, Integer page, Integer size) {
        int p = page == null || page < 1 ? 1 : page;
        int s = size == null || size < 1 ? 20 : Math.min(size, 200);

        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        java.util.List<Object> args = new java.util.ArrayList<>();
        java.util.List<String> typeIds = resolveVdTypeIds(vdTypeName);
        if (org.springframework.util.StringUtils.hasText(vdTypeName)) {
            if (typeIds.isEmpty()) {
                // 类型在公共数据里不存在 → 结果为空（原系统同样查不到）
                where.append(" AND 1=0 ");
            } else {
                where.append(" AND vd.VdType IN (")
                        .append(String.join(",", java.util.Collections.nCopies(typeIds.size(), "?")))
                        .append(") ");
                args.addAll(typeIds);
            }
        }
        if (org.springframework.util.StringUtils.hasText(keyword)) {
            where.append(" AND (vd.VdShortName LIKE ? OR vd.VdName LIKE ? OR vd.VdCodeOld LIKE ?) ");
            String like = "%" + keyword + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM VD_Vendor vd" + where, Long.class, args.toArray());

        args.add(s);
        args.add((p - 1) * s);
        java.util.List<java.util.Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT vd.Id AS id, vd.VdCodeOld AS vdCode, vd.VdName AS vdName,
                       vd.VdShortName AS vdShortName, vd.VdType AS vdType,
                       vd.ProvinceId AS provinceId, vd.CityId AS cityId, vd.Addr AS addr,
                       vd.Merchandiser AS merchandiser, vd.QC AS qc,
                       vd.MthCapacityAvg AS mthCapacityAvg, vd.DayCapacityAvg AS dayCapacityAvg,
                       vd.QcNo AS qcNo, vd.QcCode AS qcCode, vd.IsEnabled AS isEnabled
                FROM VD_Vendor vd
                """ + where + " ORDER BY vd.VdShortName LIMIT ? OFFSET ?", args.toArray());

        // 类型名称回填：原系统列表要显示 VdTypeName
        java.util.Map<String, String> typeNameById = new java.util.HashMap<>();
        for (java.util.Map<String, Object> r : jdbcTemplate.queryForList("""
                SELECT Code, Name FROM BASE_ComDataHeader
                WHERE HeadCode IS NOT NULL AND HeadCode <> '' AND Code IS NOT NULL AND Code <> ''
                """)) {
            Object c = r.get("Code");
            Object n = r.get("Name");
            if (c != null && n != null) {
                typeNameById.put(String.valueOf(c), String.valueOf(n));
            }
        }
        for (java.util.Map<String, Object> row : rows) {
            Object t = row.get("vdType");
            row.put("vdTypeName", t == null ? null : typeNameById.get(String.valueOf(t)));
        }
        return com.easywing.platform.scm.common.api.PageResult.of(rows, total == null ? 0L : total);
    }

    @Override
    public java.util.List<java.util.Map<String, Object>> listOptions(String vdTypeName, String keyword) {
        StringBuilder sql = new StringBuilder("""
                SELECT vd.Id AS id,
                       CONCAT(IFNULL(vd.VdCodeOld,''), '_', IFNULL(vd.VdShortName,'')) AS vdInfo,
                       vd.VdShortName AS vdShortName, vd.VdType AS vdType
                FROM VD_Vendor vd WHERE IFNULL(vd.IsEnabled, 1) = 1
                """);
        java.util.List<Object> args = new java.util.ArrayList<>();
        java.util.List<String> typeIds = resolveVdTypeIds(vdTypeName);
        if (org.springframework.util.StringUtils.hasText(vdTypeName)) {
            if (typeIds.isEmpty()) {
                return java.util.List.of();
            }
            sql.append(" AND vd.VdType IN (")
                    .append(String.join(",", java.util.Collections.nCopies(typeIds.size(), "?")))
                    .append(") ");
            args.addAll(typeIds);
        }
        if (org.springframework.util.StringUtils.hasText(keyword)) {
            sql.append(" AND (vd.VdShortName LIKE ? OR vd.VdName LIKE ?) ");
            String like = "%" + keyword + "%";
            args.add(like);
            args.add(like);
        }
        sql.append(" ORDER BY vd.VdShortName LIMIT 500");
        return jdbcTemplate.queryForList(sql.toString(), args.toArray());
    }
}
