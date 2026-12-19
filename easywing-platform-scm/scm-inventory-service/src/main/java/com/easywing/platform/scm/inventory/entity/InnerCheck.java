package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * InnerCheck 实体
 * <p>
 * 对应表 <code>MTR_InnerCheck</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_InnerCheck")
public class InnerCheck extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * VdMtrCode
     */
    @TableField("VdMtrCode")
    private String vdMtrCode;

    /**
     * InnerIngredient
     */
    @TableField("InnerIngredient")
    private String innerIngredient;

    /**
     * InnerCheckDate
     */
    @TableField("InnerCheckDate")
    private LocalDateTime innerCheckDate;

    /**
     * IsNeedOutCheck
     */
    @TableField("IsNeedOutCheck")
    private Boolean isNeedOutCheck;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;
}
