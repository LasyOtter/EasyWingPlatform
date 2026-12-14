package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * BandData 实体
 * <p>
 * 对应表 <code>DS_BandData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_BandData")
public class BandData extends ScmBaseEntity {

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
     * BandYear
     */
    @TableField("BandYear")
    private Integer bandYear;

    /**
     * DsBand
     */
    @TableField("DsBand")
    private String dsBand;

    /**
     * ItemBand
     */
    @TableField("ItemBand")
    private String itemBand;

    /**
     * NewDate
     */
    @TableField("NewDate")
    private LocalDateTime newDate;

}

