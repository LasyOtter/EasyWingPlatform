package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 售后服务 实体
 * <p>
 * 对应表 <code>AfterSales</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("AfterSales")
public class AfterSales extends ScmBaseEntity {

    /**
     * AfterSalesNum
     */
    @TableField("AfterSalesNum")
    private String afterSalesNum;

    /**
     * OrderId
     */
    @TableField("OrderId")
    private String orderId;

    /**
     * ExceptionType
     */
    @TableField("ExceptionType")
    private String exceptionType;

    /**
     * Status
     */
    @TableField("Status")
    private String status;

    /**
     * ResponsibleParty
     */
    @TableField("ResponsibleParty")
    private String responsibleParty;

    /**
     * Conclusion
     */
    @TableField("Conclusion")
    private String conclusion;

    /**
     * ApplyUserId
     */
    @TableField("ApplyUserId")
    private String applyUserId;

    /**
     * ApplyDate
     */
    @TableField("ApplyDate")
    private LocalDateTime applyDate;

    /**
     * CloseDate
     */
    @TableField("CloseDate")
    private LocalDateTime closeDate;

}

