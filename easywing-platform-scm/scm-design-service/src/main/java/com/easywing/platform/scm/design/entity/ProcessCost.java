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
 * ProcessCost 实体
 * <p>
 * 对应表 <code>CST_ProcessCost</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("CST_ProcessCost")
public class ProcessCost implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 成本类别：生产加工 / 二次加工 / ODM成本（三套成本共用本表，以此区分）
     */
    @TableField("Category")
    private String category;

    /**
     * 关联设计ID（费用代码与唯一性均按此）
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 费用代码：设计款号 + 类别字母(P/E/M) + 两位流水号，如 YG17B14030P01（新增时自动生成）
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ColorId（二次加工、ODM成本必填；生产加工可为空）
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * CostUnit
     */
    @TableField("CostUnit")
    private String costUnit;

    /**
     * UseNum
     */
    @TableField("UseNum")
    private Double useNum;

    /**
     * Price
     */
    @TableField("Price")
    private Double price;

    /**
     * DevPrice
     */
    @TableField("DevPrice")
    private Double devPrice;

    /**
     * PriceLevel1
     */
    @TableField("PriceLevel1")
    private Double priceLevel1;

    /**
     * PriceLevel2
     */
    @TableField("PriceLevel2")
    private Double priceLevel2;

    /**
     * PriceLevel3
     */
    @TableField("PriceLevel3")
    private Double priceLevel3;

    /**
     * PriceLevel4
     */
    @TableField("PriceLevel4")
    private Double priceLevel4;

    /**
     * PriceLevel5
     */
    @TableField("PriceLevel5")
    private Double priceLevel5;

    /**
     * TaxPoint
     */
    @TableField("TaxPoint")
    private Double taxPoint;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * ProcessCategory
     */
    @TableField("ProcessCategory")
    private String processCategory;

    /**
     * ProcessVdId
     */
    @TableField("ProcessVdId")
    private String processVdId;

    /**
     * 审核状态：0待提交 1审核中 2退回 3通过 4拒绝（Record_Audit 语义）
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * 当前审核人
     */
    @TableField("AuditUser")
    private String auditUser;

    /**
     * 当前审核步骤
     */
    @TableField("AuditStep")
    private String auditStep;

    /**
     * 下一审核步骤
     */
    @TableField("AuditStepNext")
    private String auditStepNext;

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
     * IsContainTaxProfit
     */
    @TableField("IsContainTaxProfit")
    private Boolean isContainTaxProfit;

}

