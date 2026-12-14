package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ApplyMaterielHeader 实体
 * <p>
 * 对应表 <code>PO_ApplyMaterielHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_ApplyMaterielHeader")
public class ApplyMaterielHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * OrderCatagory
     */
    @TableField("OrderCatagory")
    private String orderCatagory;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * DesignYear
     */
    @TableField("DesignYear")
    private Integer designYear;

    /**
     * DesignSeason
     */
    @TableField("DesignSeason")
    private String designSeason;

    /**
     * Designer
     */
    @TableField("Designer")
    private String designer;

}

