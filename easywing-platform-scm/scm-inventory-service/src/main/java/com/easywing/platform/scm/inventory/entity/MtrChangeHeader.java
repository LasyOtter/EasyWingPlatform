package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MtrChangeHeader 实体
 * <p>
 * 对应表 <code>MTR_MtrChangeHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_MtrChangeHeader")
public class MtrChangeHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * ChangeCategory
     */
    @TableField("ChangeCategory")
    private String changeCategory;

    /**
     * NewMtrCodeId
     */
    @TableField("NewMtrCodeId")
    private String newMtrCodeId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * OldVdMtrId
     */
    @TableField("OldVdMtrId")
    private String oldVdMtrId;

    /**
     * NewVdMtrId
     */
    @TableField("NewVdMtrId")
    private String newVdMtrId;

    /**
     * OldItemPrice
     */
    @TableField("OldItemPrice")
    private Double oldItemPrice;

    /**
     * NewItemPrice
     */
    @TableField("NewItemPrice")
    private Double newItemPrice;

    /**
     * ChangeType
     */
    @TableField("ChangeType")
    private String changeType;

    /**
     * ChangeMode
     */
    @TableField("ChangeMode")
    private String changeMode;

    /**
     * ItemSkcId
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * OldEffectiveMtrWidth
     */
    @TableField("OldEffectiveMtrWidth")
    private Double oldEffectiveMtrWidth;

    /**
     * NewMtrWidth
     */
    @TableField("NewMtrWidth")
    private Double newMtrWidth;

    /**
     * ConfirmEffectiveMtrWidth
     */
    @TableField("ConfirmEffectiveMtrWidth")
    private Double confirmEffectiveMtrWidth;

    /**
     * OldDispersePrice
     */
    @TableField("OldDispersePrice")
    private Double oldDispersePrice;

    /**
     * NewDispersePrice
     */
    @TableField("NewDispersePrice")
    private Double newDispersePrice;

    /**
     * OldDisperseQty
     */
    @TableField("OldDisperseQty")
    private Integer oldDisperseQty;

    /**
     * NewDisperseQty
     */
    @TableField("NewDisperseQty")
    private Integer newDisperseQty;

    /**
     * ChangeMtrType
     */
    @TableField("ChangeMtrType")
    private String changeMtrType;

    /**
     * ChangeReason
     */
    @TableField("ChangeReason")
    private String changeReason;

}

