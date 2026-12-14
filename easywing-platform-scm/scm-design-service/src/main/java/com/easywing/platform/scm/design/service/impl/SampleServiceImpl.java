package com.easywing.platform.scm.design.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.core.exception.ErrorCode;
import com.easywing.platform.scm.design.entity.Sample;
import com.easywing.platform.scm.design.mapper.SampleMapper;
import com.easywing.platform.scm.design.service.SampleService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.Serializable;

/**
 * 样品管理 服务实现
 * <p>
 * 覆盖 CRUD，植入样品编号唯一、关联设计必填与制作状态机（待制作→制作中→待评审→已完成）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Service
public class SampleServiceImpl extends ServiceImpl<SampleMapper, Sample> implements SampleService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    public SampleServiceImpl(org.springframework.jdbc.core.JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** 待制作 */
    public static final int STATUS_TODO = 0;
    /** 制作中 */
    public static final int STATUS_MAKING = 1;
    /** 待评审 */
    public static final int STATUS_REVIEW = 2;
    /** 已完成 */
    public static final int STATUS_DONE = 3;

    /** 关联设计必填 */
    private void validateRequired(Sample e) {
        if (!StringUtils.hasText(e.getSampleNo())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "样品编号(SampleNo)必填");
        }
        if (!StringUtils.hasText(e.getDesignCode())) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "关联设计(DesignCode)必填");
        }
    }

    /** 样品编号唯一（排除自身） */
    private void validateNo(Sample e) {
        if (!StringUtils.hasText(e.getSampleNo())) {
            return;
        }
        LambdaQueryWrapper<Sample> q = new LambdaQueryWrapper<>();
        q.eq(Sample::getSampleNo, e.getSampleNo());
        if (StringUtils.hasText(e.getId())) {
            q.ne(Sample::getId, e.getId());
        }
        if (count(q) > 0) {
            throw new BizException(ErrorCode.RESOURCE_ALREADY_EXISTS, "样品编号已存在: " + e.getSampleNo());
        }
    }

    @Override
    public boolean save(Sample entity) {
        validateRequired(entity);
        validateNo(entity);
        if (entity.getSampleStatus() == null) {
            entity.setSampleStatus(STATUS_TODO);
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(Sample entity) {
        Sample old = getById(entity.getId());
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + entity.getId());
        }
        validateNo(entity);
        Integer oldStatus = old.getSampleStatus();
        if (oldStatus != null && oldStatus == STATUS_DONE) {
            throw new BizException(ErrorCode.OPERATION_NOT_ALLOWED, "已完成样品不可编辑");
        }
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Serializable id) {
        Sample old = getById(id);
        if (old == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        return super.removeById(id);
    }

    @Override
    public void startProduce(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() != null && e.getSampleStatus() != STATUS_TODO) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待制作样品可开始制作");
        }
        e.setSampleStatus(STATUS_MAKING);
        super.updateById(e);
    }

    @Override
    public void submitReview(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() == null || e.getSampleStatus() != STATUS_MAKING) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅制作中的样品可提交评审");
        }
        e.setSampleStatus(STATUS_REVIEW);
        super.updateById(e);
    }

    @Override
    public Sample createSample(Sample entity) {
        validateRequired(entity);
        validateNo(entity);
        entity.setId(null);
        // 原 SampleInvIn._Add：新入库样衣状态为 0
        if (entity.getSampleStatus() == null) {
            entity.setSampleStatus(STATUS_TODO);
        }
        super.save(entity);
        return entity;
    }

    @Override
    public com.easywing.platform.scm.common.api.PageResult<java.util.Map<String, Object>> pageWithDetail(
            com.easywing.platform.scm.common.api.PageQuery query, String designCode, String sampleNo) {
        StringBuilder sql = new StringBuilder("""
                SELECT s.Id AS id, s.SampleNo AS sampleNo, s.SampleSource AS sampleSource,
                       s.SampleCategory AS sampleCategory, s.SampleOrderId AS sampleOrderId,
                       s.DesignCode AS designCode, s.ColorId AS colorId, c.Name AS colorName, c.Code AS colorCode,
                       s.StyleType1 AS styleType1, s.StyleType2 AS styleType2, s.StyleType3 AS styleType3,
                       s.WarehouseId AS warehouseId, w.WarehouseName AS warehouseName,
                       s.SampleStatus AS sampleStatus, s.Remark AS remark,
                       so.OrderNum AS orderNum, so.Status AS orderStatus, so.Category AS orderCategory,
                       ds.DesignYear AS designYear, ds.DesignSeason AS designSeason,
                       org.OrganizationName AS organizationName,
                       s.CreateBy AS createBy, s.CreateDate AS createDate,
                       s.ModifyBy AS modifyBy, s.ModifyDate AS modifyDate
                  FROM DS_Sample s
                  LEFT JOIN DS_SampleOrder so ON so.Id = s.SampleOrderId
                  LEFT JOIN DS_Design ds ON ds.Id = so.DsId
                  LEFT JOIN SYS_Organization org ON org.OrganizationId = ds.OrganizationId
                  LEFT JOIN BASE_Color c ON c.Id = s.ColorId
                  LEFT JOIN MTR_Warehouse w ON w.Id = s.WarehouseId
                 WHERE 1 = 1
                """);
        java.util.List<Object> args = new java.util.ArrayList<>();
        if (StringUtils.hasText(designCode)) {
            sql.append(" AND s.DesignCode LIKE ?");
            args.add("%" + designCode.trim() + "%");
        }
        if (StringUtils.hasText(sampleNo)) {
            sql.append(" AND s.SampleNo LIKE ?");
            args.add("%" + sampleNo.trim() + "%");
        }
        Long distinctTotal = jdbc.queryForObject("SELECT COUNT(*) FROM DS_Sample s WHERE 1=1"
                + (StringUtils.hasText(designCode) ? " AND s.DesignCode LIKE ?" : "")
                + (StringUtils.hasText(sampleNo) ? " AND s.SampleNo LIKE ?" : ""), Long.class,
                args.toArray());
        int pageNum = query.getPage() < 1 ? 1 : (int) query.getPage();
        int pageSize = query.getSize() < 1 ? 20 : (int) query.getSize();
        java.util.List<Object> pageArgs = new java.util.ArrayList<>(args);
        pageArgs.add(pageSize);
        pageArgs.add((pageNum - 1) * pageSize);
        java.util.List<java.util.Map<String, Object>> rows = jdbc.queryForList(
                sql + " ORDER BY s.CreateDate DESC LIMIT ? OFFSET ?", pageArgs.toArray());
        return com.easywing.platform.scm.common.api.PageResult.of(rows, distinctTotal == null ? 0L : distinctTotal);
    }

    @Override
    public void complete(String id) {
        Sample e = getById(id);
        if (e == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND, "样品不存在: " + id);
        }
        if (e.getSampleStatus() == null || e.getSampleStatus() != STATUS_REVIEW) {
            throw new BizException(ErrorCode.RESOURCE_CONFLICT, "仅待评审的样品可完成");
        }
        e.setSampleStatus(STATUS_DONE);
        super.updateById(e);
    }
}
