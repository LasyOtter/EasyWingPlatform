package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 单号计数器（BASE_OrderNum）的本服务查询实体
 * <p>
 * 表由 base 服务维护，设计服务取号时需要行锁读取当前计数器，故在本服务声明轻量实体，
 * Details 见 {@code OrderNumMapper}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("BASE_OrderNum")
public class OrderNumExt extends ScmAuditBase {

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    @TableField("Catagory")
    private String catagory;

    @TableField("OrderYear")
    private Integer orderYear;

    @TableField("OrderMonth")
    private Integer orderMonth;

    @TableField("OrderDay")
    private Integer orderDay;

    @TableField("CurIndex")
    private Long curIndex;
}
