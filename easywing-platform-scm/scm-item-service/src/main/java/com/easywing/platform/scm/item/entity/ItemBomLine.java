package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemBomLine 实体
 * <p>
 * 对应表 <code>DS_ItemBomLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemBomLine")
public class ItemBomLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrCatagory
     */
    @TableField("MtrCatagory")
    private String mtrCatagory;

    /**
     * IsCustom
     */
    @TableField("IsCustom")
    private Integer isCustom;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * VdMtrId
     */
    @TableField("VdMtrId")
    private String vdMtrId;

    /**
     * EffectiveMtrWidth
     */
    @TableField("EffectiveMtrWidth")
    private Double effectiveMtrWidth;

    /**
     * UsePart
     */
    @TableField("UsePart")
    private String usePart;

    /**
     * BevUseNum
     */
    @TableField("BevUseNum")
    private Double bevUseNum;

    /**
     * ItemUseNum
     */
    @TableField("ItemUseNum")
    private Double itemUseNum;

    /**
     * NewUseNum
     */
    @TableField("NewUseNum")
    private Double newUseNum;

    /**
     * Wastage
     */
    @TableField("Wastage")
    private Double wastage;

    /**
     * IsCountDis
     */
    @TableField("IsCountDis")
    private Boolean isCountDis;

}

