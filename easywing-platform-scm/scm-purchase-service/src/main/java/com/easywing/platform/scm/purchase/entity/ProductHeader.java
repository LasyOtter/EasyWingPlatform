package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 采购订单 实体
 * <p>
 * 对应表 <code>PO_ProductHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("PO_ProductHeader")
public class ProductHeader implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderStatus
     */
    @TableField("OrderStatus")
    private Integer orderStatus;

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * OrderCategory
     */
    @TableField("OrderCategory")
    private String orderCategory;

    /**
     * SaleCatagory
     */
    @TableField("SaleCatagory")
    private String saleCatagory;

    /**
     * PutawayDate
     */
    @TableField("PutawayDate")
    private LocalDateTime putawayDate;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

    /**
     * CompleteUser
     */
    @TableField("CompleteUser")
    private String completeUser;

    /**
     * CompleteCategory
     */
    @TableField("CompleteCategory")
    private String completeCategory;

    /**
     * StorageOntimeDate
     */
    @TableField("StorageOntimeDate")
    private LocalDateTime storageOntimeDate;

    /**
     * StorageOntimePer
     */
    @TableField("StorageOntimePer")
    private Double storageOntimePer;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * ModifyBy
     */
    @TableField("ModifyBy")
    private String modifyBy;

    /**
     * ModifyDate
     */
    @TableField("ModifyDate")
    private LocalDateTime modifyDate;

    /**
     * Att1
     */
    @TableField("Att1")
    private Double att1;

    /**
     * Att2
     */
    @TableField("Att2")
    private Double att2;

    /**
     * Att3
     */
    @TableField("Att3")
    private Double att3;

    /**
     * Att4
     */
    @TableField("Att4")
    private String att4;

    /**
     * Att5
     */
    @TableField("Att5")
    private String att5;

    /**
     * Att6
     */
    @TableField("Att6")
    private String att6;

    /**
     * CloseOrderDate
     */
    @TableField("CloseOrderDate")
    private LocalDateTime closeOrderDate;

    /**
     * CloseRemark
     */
    @TableField("CloseRemark")
    private String closeRemark;

    /**
     * AcctStatus
     */
    @TableField("AcctStatus")
    private Boolean acctStatus;

    /**
     * PoQtyTotal
     */
    @TableField("PoQtyTotal")
    private Double poQtyTotal;

    /**
     * CutQtyTotal
     */
    @TableField("CutQtyTotal")
    private Double cutQtyTotal;

    /**
     * ReqStorageDateMax
     */
    @TableField("ReqStorageDateMax")
    private LocalDateTime reqStorageDateMax;

    /**
     * ReqStorageDateMin
     */
    @TableField("ReqStorageDateMin")
    private LocalDateTime reqStorageDateMin;

    /**
     * NewReqStorageDateMax
     */
    @TableField("NewReqStorageDateMax")
    private LocalDateTime newReqStorageDateMax;

    /**
     * NewReqStorageDateMin
     */
    @TableField("NewReqStorageDateMin")
    private LocalDateTime newReqStorageDateMin;

    /**
     * HqRtReqStorageDateMax
     */
    @TableField("HqRtReqStorageDateMax")
    private LocalDateTime hqRtReqStorageDateMax;

    /**
     * HqRtReqStorageDateMin
     */
    @TableField("HqRtReqStorageDateMin")
    private LocalDateTime hqRtReqStorageDateMin;

    /**
     * ItemSkcIdMax
     */
    @TableField("ItemSkcIdMax")
    private String itemSkcIdMax;

    /**
     * SkcCountTotal
     */
    @TableField("SkcCountTotal")
    private Integer skcCountTotal;

    /**
     * ItemColors
     */
    @TableField("ItemColors")
    private String itemColors;

    /**
     * ItemColorNames
     */
    @TableField("ItemColorNames")
    private String itemColorNames;

    /**
     * ItemColorCodes
     */
    @TableField("ItemColorCodes")
    private String itemColorCodes;

    /**
     * CheckPoQtyLimitTips
     */
    @TableField("CheckPoQtyLimitTips")
    private String checkPoQtyLimitTips;

    /**
     * PoVdId
     */
    @TableField("PoVdId")
    private String poVdId;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * IsAutoStorage
     */
    @TableField("IsAutoStorage")
    private Boolean isAutoStorage;

    /**
     * Merchandiser
     */
    @TableField("Merchandiser")
    private String merchandiser;

    /** 制单号（原系统 PO_ProductHeader.OrderNum，送检清单等跨表关联依赖） */
    @TableField("OrderNum")
    private String orderNum;

    /** 设计档案 ID（原系统字段，送检清单推导依赖） */
    @TableField("DsId")
    private String dsId;

    /** 组织 ID */
    @TableField("OrgId")
    private Integer orgId;

    /** 组织 ID（事业部） */
    @TableField("OrganizationId")
    private Integer organizationId;

    /** 审核状态（原系统 PO_ProductHeader.AuditStatus，3=已审） */
    @TableField("AuditStatus")
    private Integer auditStatus;
}
