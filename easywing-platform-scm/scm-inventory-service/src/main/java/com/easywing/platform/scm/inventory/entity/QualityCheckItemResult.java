package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * QualityCheckItemResult 实体
 * <p>
 * 对应表 <code>MTR_QualityCheckItemResult</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_QualityCheckItemResult")
public class QualityCheckItemResult extends ScmBaseEntity {

    /**
     * QualityCheckId
     */
    @TableField("QualityCheckId")
    private String qualityCheckId;

    /**
     * QualityCheckItemId
     */
    @TableField("QualityCheckItemId")
    private String qualityCheckItemId;

    /**
     * CheckVaule
     */
    @TableField("CheckVaule")
    private String checkVaule;

    /**
     * CheckResult
     */
    @TableField("CheckResult")
    private String checkResult;

}

