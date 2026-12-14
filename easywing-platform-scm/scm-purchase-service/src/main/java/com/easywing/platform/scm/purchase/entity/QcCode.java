package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * QcCode 实体
 * <p>
 * 对应表 <code>VD_QcCode</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("VD_QcCode")
public class QcCode extends ScmBaseEntity {

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * QcNo
     */
    @TableField("QcNo")
    private String qcNo;

    /**
     * QcCode
     */
    @TableField("QcCode")
    private String qcCode;

}

