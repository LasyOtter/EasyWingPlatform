package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 物料采购订单 实体
 * <p>
 * 对应表 <code>PO_MaterielHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_MaterielHeader")
public class MaterielHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * OrderStatus
     */
    @TableField("OrderStatus")
    private String orderStatus;

}

