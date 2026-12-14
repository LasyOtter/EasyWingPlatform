package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SkcPoTrace 实体
 * <p>
 * 对应表 <code>WARN_SkcPoTrace</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WARN_SkcPoTrace")
public class SkcPoTrace extends ScmBaseEntity {

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrganizationId
     */
    @TableField("OrganizationId")
    private Integer organizationId;

    /**
     * DsId
     */
    @TableField("DsId")
    private String dsId;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * TecSampleReceiveDate
     */
    @TableField("TecSampleReceiveDate")
    private LocalDateTime tecSampleReceiveDate;

    /**
     * TecSampleReceiveDate_D
     */
    @TableField("TecSampleReceiveDate_D")
    private LocalDateTime tecSampleReceiveDateD;

    /**
     * TecSampleReceiveDate_U
     */
    @TableField("TecSampleReceiveDate_U")
    private String tecSampleReceiveDateU;

    /**
     * CreateFrom
     */
    @TableField("CreateFrom")
    private String createFrom;

}

