package com.easywing.platform.scm.purchase.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easywing.platform.scm.purchase.entity.Vendor;

/**
 * 供应商管理 服务接口
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public interface VendorService extends IService<Vendor> {

    /** 停用供应商 */
    void disable(String id);

    /** 启用供应商 */
    void enable(String id);

    /** 更新资质字段（经营/账务/银行账户） */
    void updateQualifications(String id, Vendor qual);

    /** 资质状态判定：有效/待补充/已过期 */
    QualificationStatus getQualificationStatus(String id);

    /**
     * 供应商档案三视图分页（原 {@code /fnc/vd}、{@code /scs}、{@code /ycl}）。
     * <p>原系统按 {@code CHARINDEX(VdType, AttVal1) > 0} 模糊匹配类型名称；
     * 新库公共数据为单表结构（{@code BASE_ComDataHeader}，{@code HeadCode} 为空是头），
     * 语义等价：在该表里找 {@code Name = vdTypeName 且 HeadCode 为空} 的类型编码，
     * 再看供应商的 {@code VdType} 是否命中。
     *
     * @param vdTypeName 类型名称（生产商/原材料商），为空则不过滤
     */
    com.easywing.platform.scm.common.api.PageResult<java.util.Map<String, Object>> pageByPageType(
            String vdTypeName, String keyword, Integer page, Integer size);

    /**
     * 供应商下拉选项（原 {@code VD/Vendor_Select}）。
     */
    java.util.List<java.util.Map<String, Object>> listOptions(String vdTypeName, String keyword);

    /**
     * 更新供应商产能（原 {@code PDC/VdCapacity/_Edit} 与 {@code VdCapacityDay/_Edit}）。
     * <p>原规则：产能上浮比例不可为负。
     */
    void updateCapacity(String id, Integer mthCapacityAvg, Integer dayCapacityAvg, Double dayCapacityAvgUpRatio);

    /**
     * 更新供应商质检代码（原 {@code PDC/VdQcCode/_Edit}）。
     * <p>检验号代号全局唯一；201~210 为特殊代号由 Controller 前置拦截。
     */
    void updateQcCode(String id, String qcNo, String qcCode);

    /**
     * 更新面辅料商月采购限额（原 {@code PDC/MtrCapacityMonth/_Edit}，支持批量 ids）。
     * <p>原规则：限额不可为负（原文案误写为“上浮比例（%）能不低于0”，按限额口径修正）；
     * 批量编辑且备注为空时保留原备注，避免覆盖不同供应商的备注。
     */
    void updateMonthlyPoLimit(
            String id,
            Integer mthCapacityAvgOfMtrPoAmt,
            Double mthCapacityAvgOfMtrPoAmtUpRatio,
            String remark,
            boolean batchEdit);

    /** 资质状态（缺省字段列表） */
    record QualificationStatus(String status, java.util.List<String> missingFields) {
        /** 有效 */
        public static final String VALID = "VALID";
        /** 待补充 */
        public static final String INCOMPLETE = "INCOMPLETE";
        /** 已过期 */
        public static final String EXPIRED = "EXPIRED";
    }
}
