package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设计域跨服务查询的轻量实体（仅用于 MyBatis-Plus Wrapper 单表查询，不参与本服务业务 CRUD）
 * <p>
 * 这些表由其他 SCM 服务维护，本服务的 DesignLookupMapper 查询时通过 {@code @TableName} 指定表名，
 * 字段投影通过 {@code QueryWrapper.select(...)} 完成，故实体不声明业务列。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class LookupExt {

    private LookupExt() {}

    /** BASE_Color */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("BASE_Color")
    public static class Color extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** VD_Vendor */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("VD_Vendor")
    public static class Vendor extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** Sys_Config */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("Sys_Config")
    public static class Config extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.AUTO)
        private Integer id;
    }

    /** DS_Design（含 OrgId / OrganizationId 等实体未映射列的查询投影） */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("DS_Design")
    public static class DesignRow extends ScmAuditBase {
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

    /** DS_ItemBomHeader */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("DS_ItemBomHeader")
    public static class ItemBomHeader extends ScmAuditBase {
        @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
        private String headId;
    }

    /** PO_ProductLine */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("PO_ProductLine")
    public static class ProductLine extends ScmAuditBase {
        @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
        private String lineId;
    }

    /** PO_AutoProduct1 */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("PO_AutoProduct1")
    public static class AutoProduct1 extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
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

    /** CST_VdMtrPrice */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("CST_VdMtrPrice")
    public static class VdMtrPrice extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** EXT_ItemStyleTypeData */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("EXT_ItemStyleTypeData")
    public static class StyleTypeData extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }

    /** EXT_ItemTechTplLine */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("EXT_ItemTechTplLine")
    public static class TechTplLine extends ScmAuditBase {
        @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
        private String lineId;
    }

    /** SYS_Organization */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("SYS_Organization")
    public static class Organization extends ScmAuditBase {
        @TableId(value = "OrganizationId", type = IdType.AUTO)
        private Integer organizationId;
    }

    /** MTR_Warehouse */
    @Data
    @EqualsAndHashCode(callSuper = true)
    @TableName("MTR_Warehouse")
    public static class Warehouse extends ScmAuditBase {
        @TableId(value = "Id", type = IdType.ASSIGN_UUID)
        private String id;
    }
}
