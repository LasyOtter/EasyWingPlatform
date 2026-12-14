package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ItemPoLimit 实体
 * <p>
 * 对应表 <code>PLN_ItemPoLimit</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PLN_ItemPoLimit")
public class ItemPoLimit extends ScmBaseEntity {

    /**
     * PlanCategory
     */
    @TableField("PlanCategory")
    private String planCategory;

    /**
     * PlanDate
     */
    @TableField("PlanDate")
    private LocalDateTime planDate;

    /**
     * PlanLimit
     */
    @TableField("PlanLimit")
    private Integer planLimit;

}

