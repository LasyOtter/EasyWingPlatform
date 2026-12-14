package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 库存预警 实体（Task 62）
 * <p>
 * 对应表 <code>WARN_InvWarning</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_InvWarning")
public class InvWarning extends ScmBaseEntity {

    /**
     * 仓库ID
     */
    @TableField("WarehouseId")
    private String warehouseId;

    /**
     * 物料编码ID
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * 预警类型：OUT_OF_STOCK(缺货)/OVER_STOCK(超储)
     */
    @TableField("WarningType")
    private String warningType;

    /**
     * 预警级别：TIP(提示)/WARN(警告)/CRITICAL(严重)
     */
    @TableField("WarningLevel")
    private String warningLevel;

    /**
     * 当前库存
     */
    @TableField("CurrentQty")
    private Double currentQty;

    /**
     * 安全库存
     */
    @TableField("SafeInvQty")
    private Double safeInvQty;

    /**
     * 状态：PENDING(待处理)/CONFIRMED(已确认)/HANDLED(已处理)
     */
    @TableField("Status")
    private String status;

    /**
     * 处理方式
     */
    @TableField("HandleMethod")
    private String handleMethod;

    /**
     * 处理说明
     */
    @TableField("HandleDesc")
    private String handleDesc;

    /**
     * 处理时间
     */
    @TableField("HandleDate")
    private LocalDateTime handleDate;
}
