package com.easywing.platform.scm.common.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * SCM 审计与扩展字段基类
 * <p>
 * 与 SCM 数据库设计文档对齐：审计字段 CreateBy/CreateDate/ModifyBy/ModifyDate，
 * 扩展字段 Att1~Att3（FLOAT）与 Att4~Att6（NVARCHAR），以及备注 Remark。
 * 数据库列名保留文档的 PascalCase，故全部通过 {@link TableField} 显式标注。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public abstract class ScmAuditBase implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 创建人
     */
    @TableField(value = "CreateBy", fill = FieldFill.INSERT)
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(value = "CreateDate", fill = FieldFill.INSERT)
    private LocalDateTime createDate;

    /**
     * 修改人
     */
    @TableField(value = "ModifyBy", fill = FieldFill.INSERT_UPDATE)
    private String modifyBy;

    /**
     * 修改时间
     */
    @TableField(value = "ModifyDate", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime modifyDate;

    /**
     * 扩展字段1（数值）
     */
    @TableField("Att1")
    private Double att1;

    /**
     * 扩展字段2（数值）
     */
    @TableField("Att2")
    private Double att2;

    /**
     * 扩展字段3（数值）
     */
    @TableField("Att3")
    private Double att3;

    /**
     * 扩展字段4（文本）
     */
    @TableField("Att4")
    private String att4;

    /**
     * 扩展字段5（文本）
     */
    @TableField("Att5")
    private String att5;

    /**
     * 扩展字段6（文本）
     */
    @TableField("Att6")
    private String att6;

    /**
     * 备注
     */
    @TableField("Remark")
    private String remark;
}
