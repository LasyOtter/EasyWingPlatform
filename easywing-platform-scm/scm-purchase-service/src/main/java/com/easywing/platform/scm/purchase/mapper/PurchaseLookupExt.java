package com.easywing.platform.scm.purchase.mapper;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采购域跨表查询的轻量实体（仅用于 MyBatis-Plus Wrapper 单表查询，不参与本服务业务 CRUD）。
 * <p>
 * 这些表由其他 SCM 服务维护或本服务未建实体，查询时通过 {@code @TableName} 指定表名，
 * 字段投影通过 {@code QueryWrapper.select(...)} 完成，故实体不声明业务列。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class PurchaseLookupExt {

    private PurchaseLookupExt() {}

    /** BASE_Region（整型自增主键） */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("BASE_Region")
    public static class Region extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.AUTO)
        private Integer id;
    }

    /** BASE_ComDataHeader */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("BASE_ComDataHeader")
    public static class ComDataHeader extends ScmAuditBase {
        @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
        private String headId;
    }

    /** Sys_Config */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("Sys_Config")
    public static class Config extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.AUTO)
        private Integer id;
    }

    /** BASE_Color */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("BASE_Color")
    public static class Color extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** DS_ItemSkc */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("DS_ItemSkc")
    public static class ItemSkc extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** PDC_OrderAllot */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("PDC_OrderAllot")
    public static class OrderAllot extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** FNC_CostAccountHeader */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("FNC_CostAccountHeader")
    public static class CostAccountHeader extends ScmAuditBase {
        @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
        private String headId;
    }

    /** MTR_MaterielCode */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_MaterielCode")
    public static class MaterielCode extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** MTR_Materiel */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_Materiel")
    public static class Materiel extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** MTR_VdMateriel */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_VdMateriel")
    public static class VdMateriel extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** MTR_Warehouse */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_Warehouse")
    public static class Warehouse extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** VD_Vendor（测试夹具读取原始行用） */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("VD_Vendor")
    public static class Vendor extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** MTR_Inventory */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_Inventory")
    public static class Inventory extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }
}
