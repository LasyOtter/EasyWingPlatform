package com.easywing.platform.scm.base.entity;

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
 * OrderNum 实体
 * <p>
 * 对应表 <code>BASE_OrderNum</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("BASE_OrderNum")
public class OrderNum implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Catagory
     */
    @TableField("Catagory")
    private String catagory;

    /**
     * OrderYear
     */
    @TableField("OrderYear")
    private Integer orderYear;

    /**
     * OrderMonth
     */
    @TableField("OrderMonth")
    private Integer orderMonth;

    /**
     * OrderDay
     */
    @TableField("OrderDay")
    private Integer orderDay;

    /**
     * CurIndex
     */
    @TableField("CurIndex")
    private Integer curIndex;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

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

}

