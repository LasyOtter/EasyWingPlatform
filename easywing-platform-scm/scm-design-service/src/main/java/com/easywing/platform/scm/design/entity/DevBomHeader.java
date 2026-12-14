package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * BOM管理 实体
 * <p>
 * 对应表 <code>DS_DevBomHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DevBomHeader")
public class DevBomHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 事业部（取自设计档案 OrgId）
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * 业务实体/品牌（取自设计档案 OrganizationId）
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * BomStatus
     */
    @TableField("BomStatus")
    private String bomStatus;

    /**
     * 审核状态：0=未开始 1=审批中 2=已通过 3=已驳回
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * MtrSizeMaterielId2
     */
    @TableField("MtrSizeMaterielId2")
    private String mtrSizeMaterielId2;

    /**
     * MtrPackAccessoryId
     */
    @TableField("MtrPackAccessoryId")
    private String mtrPackAccessoryId;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * OrderStatus
     */
    @TableField("OrderStatus")
    private String orderStatus;

    /**
     * ConfirmOrderBy
     */
    @TableField("ConfirmOrderBy")
    private String confirmOrderBy;

    /**
     * ConfirmOrderDate
     */
    @TableField("ConfirmOrderDate")
    private LocalDateTime confirmOrderDate;

    /**
     * CancelOrderBy
     */
    @TableField("CancelOrderBy")
    private String cancelOrderBy;

    /**
     * CancelOrderDate
     */
    @TableField("CancelOrderDate")
    private LocalDateTime cancelOrderDate;

    /**
     * BillCostOfToDhLevel1
     */
    @TableField("BillCostOfToDhLevel1")
    private Double billCostOfToDhLevel1;

    /**
     * BillCostOfToDhLevel2
     */
    @TableField("BillCostOfToDhLevel2")
    private Double billCostOfToDhLevel2;

    /**
     * BillCostOfToDhLevel3
     */
    @TableField("BillCostOfToDhLevel3")
    private Double billCostOfToDhLevel3;

    /**
     * BillCostOfToDhLevel4
     */
    @TableField("BillCostOfToDhLevel4")
    private Double billCostOfToDhLevel4;

    /**
     * DisperseQtyOfToDh
     */
    @TableField("DisperseQtyOfToDh")
    private Double disperseQtyOfToDh;

    /**
     * ProcessCostAmtOfToDh
     */
    @TableField("ProcessCostAmtOfToDh")
    private Double processCostAmtOfToDh;

    /**
     * NoPriceMtrOfToDh
     */
    @TableField("NoPriceMtrOfToDh")
    private String noPriceMtrOfToDh;

    /**
     * BillCostOfToDhDate
     */
    @TableField("BillCostOfToDhDate")
    private LocalDateTime billCostOfToDhDate;

    /**
     * BillCostOfToDhBy
     */
    @TableField("BillCostOfToDhBy")
    private String billCostOfToDhBy;

    /**
     * BillCostOfSd
     */
    @TableField("BillCostOfSd")
    private Double billCostOfSd;

}

