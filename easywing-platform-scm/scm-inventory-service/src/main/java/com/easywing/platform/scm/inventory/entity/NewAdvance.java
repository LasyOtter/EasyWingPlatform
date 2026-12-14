package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * NewAdvance 实体
 * <p>
 * 对应表 <code>WARN_NewAdvance</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_NewAdvance")
public class NewAdvance extends ScmBaseEntity {

    /**
     * NewDeliveryDate
     */
    @TableField("NewDeliveryDate")
    private LocalDateTime newDeliveryDate;

    /**
     * OrderQty
     */
    @TableField("OrderQty")
    private Integer orderQty;

    /**
     * ModPicCompleteDate
     */
    @TableField("ModPicCompleteDate")
    private LocalDateTime modPicCompleteDate;

    /**
     * DetailCompleteDate
     */
    @TableField("DetailCompleteDate")
    private LocalDateTime detailCompleteDate;

    /**
     * LinkCompleteDate
     */
    @TableField("LinkCompleteDate")
    private LocalDateTime linkCompleteDate;

}

