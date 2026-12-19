package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ProductLine 实体
 * <p>
 * 对应表 <code>PO_ProductLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_ProductLine")
public class ProductLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId（明细所属采购单）
     */
    @TableField("HeadId")
    private String headId;

    /**
     * PoStatus
     */
    @TableField("PoStatus")
    private String poStatus;

    /**
     * HqRtScheduleStatus
     */
    @TableField("HqRtScheduleStatus")
    private String hqRtScheduleStatus;

    /**
     * HqRtExceptionBeginDate
     */
    @TableField("HqRtExceptionBeginDate")
    private LocalDateTime hqRtExceptionBeginDate;

    /**
     * HqRtExceptionCompleteDate
     */
    @TableField("HqRtExceptionCompleteDate")
    private LocalDateTime hqRtExceptionCompleteDate;

    /**
     * HqRtExceptionTimeSpent
     */
    @TableField("HqRtExceptionTimeSpent")
    private Double hqRtExceptionTimeSpent;

    /**
     * HqRtExceptionReason
     */
    @TableField("HqRtExceptionReason")
    private String hqRtExceptionReason;

    /**
     * HqRtSampleScheduleStatus
     */
    @TableField("HqRtSampleScheduleStatus")
    private String hqRtSampleScheduleStatus;

    /**
     * HqRtSampleExceptionBeginDate
     */
    @TableField("HqRtSampleExceptionBeginDate")
    private LocalDateTime hqRtSampleExceptionBeginDate;

    /**
     * HqRtSampleExceptionCompleteDate
     */
    @TableField("HqRtSampleExceptionCompleteDate")
    private LocalDateTime hqRtSampleExceptionCompleteDate;

    /**
     * HqRtSampleExceptionTimeSpent
     */
    @TableField("HqRtSampleExceptionTimeSpent")
    private Double hqRtSampleExceptionTimeSpent;

    /**
     * HqRtSampleExceptionReason
     */
    @TableField("HqRtSampleExceptionReason")
    private String hqRtSampleExceptionReason;

    /**
     * ItemSkcId
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * Qty_XS
     */
    @TableField("Qty_XS")
    private Double qtyXS;

    /**
     * Qty_S
     */
    @TableField("Qty_S")
    private Double qtyS;

    /**
     * Qty_M
     */
    @TableField("Qty_M")
    private Double qtyM;

    /**
     * Qty_L
     */
    @TableField("Qty_L")
    private Double qtyL;

    /**
     * Qty_XL
     */
    @TableField("Qty_XL")
    private Double qtyXL;

    /**
     * Qty_XXL
     */
    @TableField("Qty_XXL")
    private Double qtyXXL;

    /**
     * Qty_XXXL
     */
    @TableField("Qty_XXXL")
    private Double qtyXXXL;

    /**
     * Qty_XXXXL
     */
    @TableField("Qty_XXXXL")
    private Double qtyXXXXL;

    /**
     * Qty_XXXXXL
     */
    @TableField("Qty_XXXXXL")
    private Double qtyXXXXXL;

    /**
     * Qty_FreeSize
     */
    @TableField("Qty_FreeSize")
    private Double qtyFreeSize;

    /**
     * Qty_Total
     */
    @TableField("Qty_Total")
    private Double qtyTotal;

    /**
     * TaoPer
     */
    @TableField("TaoPer")
    private Double taoPer;

    /**
     * 要求入库日期（原系统 PO_ProductLine.ReqStorageDate，在途报表按此归月）
     */
    @TableField("ReqStorageDate")
    private LocalDateTime reqStorageDate;

    /**
     * 已入库数量（原系统 PO_ProductLine.StorageQty）
     */
    @TableField("StorageQty")
    private Double storageQty;

    /**
     * NewReqStorageDate
     */
    @TableField("NewReqStorageDate")
    private LocalDateTime newReqStorageDate;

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
     * CancelDate
     */
    @TableField("CancelDate")
    private LocalDateTime cancelDate;

    /**
     * CancelUser
     */
    @TableField("CancelUser")
    private String cancelUser;

    /**
     * CancelCategory
     */
    @TableField("CancelCategory")
    private String cancelCategory;

    /**
     * CancelRemark
     */
    @TableField("CancelRemark")
    private String cancelRemark;

    /**
     * HqRtOutCheckResultDesc
     */
    @TableField("HqRtOutCheckResultDesc")
    private String hqRtOutCheckResultDesc;

    /**
     * HqRtOutCheckResultLastDate
     */
    @TableField("HqRtOutCheckResultLastDate")
    private LocalDateTime hqRtOutCheckResultLastDate;

    /**
     * ContractRemark
     */
    @TableField("ContractRemark")
    private String contractRemark;

    /**
     * HqRtReqStorageDate
     */
    @TableField("HqRtReqStorageDate")
    private LocalDateTime hqRtReqStorageDate;

    /**
     * HqRtReqStorageDateHis
     */
    @TableField("HqRtReqStorageDateHis")
    private String hqRtReqStorageDateHis;

    /**
     * HqRtRemark
     */
    @TableField("HqRtRemark")
    private String hqRtRemark;

    /**
     * HqRtModifyDate
     */
    @TableField("HqRtModifyDate")
    private LocalDateTime hqRtModifyDate;

    /**
     * HqRtModifyBy
     */
    @TableField("HqRtModifyBy")
    private String hqRtModifyBy;

    /**
     * ApplyStorageDateRemark
     */
    @TableField("ApplyStorageDateRemark")
    private String applyStorageDateRemark;

    /**
     * CstDataVerifyTips
     */
    @TableField("CstDataVerifyTips")
    private String cstDataVerifyTips;

    /**
     * CstDataVerifyDate
     */
    @TableField("CstDataVerifyDate")
    private LocalDateTime cstDataVerifyDate;

    /**
     * CstDataVerifyBy
     */
    @TableField("CstDataVerifyBy")
    private String cstDataVerifyBy;

    /**
     * S_InvQty_Kxb
     */
    @TableField("S_InvQty_Kxb")
    @JsonProperty("sInvQtyKxb")
    private Integer sInvQtyKxb;

    /**
     * S_TraQty_Kxb
     */
    @TableField("S_TraQty_Kxb")
    @JsonProperty("sTraQtyKxb")
    private Integer sTraQtyKxb;

    /**
     * S_SaleQty15D_Kxb
     */
    @TableField("S_SaleQty15D_Kxb")
    @JsonProperty("sSaleQty15DKxb")
    private Integer sSaleQty15DKxb;

    /**
     * S_InvSaleRatio15D_Limit
     */
    @TableField("S_InvSaleRatio15D_Limit")
    @JsonProperty("sInvSaleRatio15DLimit")
    private Double sInvSaleRatio15DLimit;

    /**
     * S_InvTraSaleRatio15D_Limit
     */
    @TableField("S_InvTraSaleRatio15D_Limit")
    @JsonProperty("sInvTraSaleRatio15DLimit")
    private Double sInvTraSaleRatio15DLimit;

    /**
     * S_InvTraPoSaleRatio15D_Limit
     */
    @TableField("S_InvTraPoSaleRatio15D_Limit")
    @JsonProperty("sInvTraPoSaleRatio15DLimit")
    private Double sInvTraPoSaleRatio15DLimit;

    /**
     * S_SetDate_Kxb
     */
    @TableField("S_SetDate_Kxb")
    @JsonProperty("sSetDateKxb")
    private LocalDateTime sSetDateKxb;

    /**
     * S_ItemClassRankNoSaleQtyDay7_Kxb
     */
    @TableField("S_ItemClassRankNoSaleQtyDay7_Kxb")
    @JsonProperty("sItemClassRankNoSaleQtyDay7Kxb")
    private Integer sItemClassRankNoSaleQtyDay7Kxb;

    /**
     * S_RankNoSaleQtyDay7_Kxb
     */
    @TableField("S_RankNoSaleQtyDay7_Kxb")
    @JsonProperty("sRankNoSaleQtyDay7Kxb")
    private Integer sRankNoSaleQtyDay7Kxb;

    /**
     * PoUnitPrice
     */
    @TableField("PoUnitPrice")
    private Double poUnitPrice;
}
