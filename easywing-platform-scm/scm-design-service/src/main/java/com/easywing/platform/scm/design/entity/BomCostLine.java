package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * BomCostLine 实体
 * <p>
 * 对应表 <code>DS_BomCostLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("DS_BomCostLine")
public class BomCostLine implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrType
     */
    @TableField("MtrType")
    private String mtrType;

    /**
     * IsCustom
     */
    @TableField("IsCustom")
    private Integer isCustom;

    /**
     * ItemCode
     */
    @TableField("ItemCode")
    private String itemCode;

    /**
     * VdShortName
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * UsePart
     */
    @TableField("UsePart")
    private String usePart;

    /**
     * UseNum
     */
    @TableField("UseNum")
    private Double useNum;

    /**
     * Level1
     */
    @TableField("Level1")
    private Double level1;

    /**
     * Level2
     */
    @TableField("Level2")
    private Double level2;

    /**
     * Level3
     */
    @TableField("Level3")
    private Double level3;

    /**
     * Level4
     */
    @TableField("Level4")
    private Double level4;

    /**
     * Level5
     */
    @TableField("Level5")
    private Double level5;

    /**
     * MtrPrice
     */
    @TableField("MtrPrice")
    private Double mtrPrice;

    /**
     * CostAmt1
     */
    @TableField("CostAmt1")
    private Double costAmt1;

    /**
     * CostAmt2
     */
    @TableField("CostAmt2")
    private Double costAmt2;

    /**
     * CostAmt3
     */
    @TableField("CostAmt3")
    private Double costAmt3;

    /**
     * CostAmt4
     */
    @TableField("CostAmt4")
    private Double costAmt4;

    /**
     * CostAmt5
     */
    @TableField("CostAmt5")
    private Double costAmt5;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreateBy
     */
    @TableField("CreateBy")
    private String createBy;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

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

}

