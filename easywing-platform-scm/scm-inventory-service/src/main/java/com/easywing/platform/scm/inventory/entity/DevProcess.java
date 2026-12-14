package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * DevProcess 实体
 * <p>
 * 对应表 <code>WARN_DevProcess</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_DevProcess")
public class DevProcess extends ScmBaseEntity {

    /**
     * NodeName
     */
    @TableField("NodeName")
    private String nodeName;

    /**
     * NodeDate
     */
    @TableField("NodeDate")
    private LocalDateTime nodeDate;

    /**
     * PlanQty
     */
    @TableField("PlanQty")
    private Integer planQty;

    /**
     * ActualQty
     */
    @TableField("ActualQty")
    private Integer actualQty;

}

