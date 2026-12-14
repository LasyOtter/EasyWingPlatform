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
 * MtrNum 实体
 * <p>
 * 对应表 <code>BASE_MtrNum</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("BASE_MtrNum")
public class MtrNum implements Serializable {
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
     * CatagorySub
     */
    @TableField("CatagorySub")
    private String catagorySub;

    /**
     * MtrYear
     */
    @TableField("MtrYear")
    private Integer mtrYear;

    /**
     * MtrMonth
     */
    @TableField("MtrMonth")
    private Integer mtrMonth;

    /**
     * MtrDay
     */
    @TableField("MtrDay")
    private Integer mtrDay;

    /**
     * CurIndex
     */
    @TableField("CurIndex")
    private Integer curIndex;

    /**
     * MtrNum
     */
    @TableField("MtrNum")
    private String mtrNum;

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

