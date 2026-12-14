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
 * QualityStandard 实体
 * <p>
 * 对应表 <code>BASE_QualityStandard</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("BASE_QualityStandard")
public class QualityStandard implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * StandardNum
     */
    @TableField("StandardNum")
    private String standardNum;

    /**
     * StandardName
     */
    @TableField("StandardName")
    private String standardName;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * Explain
     */
    @TableField("Explain")
    private String explain;

    /**
     * QualityGrade
     */
    @TableField("QualityGrade")
    private String qualityGrade;

    /**
     * BillDate
     */
    @TableField("BillDate")
    private LocalDateTime billDate;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * ModifyBy
     */
    @TableField("ModifyBy")
    private String modifyBy;

    /**
     * ModifyDate
     */
    @TableField("ModifyDate")
    private LocalDateTime modifyDate;

}

