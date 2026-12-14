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
 * BomCostHeader 实体
 * <p>
 * 对应表 <code>DS_BomCostHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("DS_BomCostHeader")
public class BomCostHeader implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * BomHeadId
     */
    @TableField("BomHeadId")
    private String bomHeadId;

    /**
     * BomCost1
     */
    @TableField("BomCost1")
    private Double bomCost1;

    /**
     * BomCost2
     */
    @TableField("BomCost2")
    private Double bomCost2;

    /**
     * BomCost3
     */
    @TableField("BomCost3")
    private Double bomCost3;

    /**
     * BomCost4
     */
    @TableField("BomCost4")
    private Double bomCost4;

    /**
     * BomCost5
     */
    @TableField("BomCost5")
    private Double bomCost5;

    /**
     * BomType
     */
    @TableField("BomType")
    private String bomType;

    /**
     * DisText
     */
    @TableField("DisText")
    private String disText;

    /**
     * Tax
     */
    @TableField("Tax")
    private Double tax;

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

