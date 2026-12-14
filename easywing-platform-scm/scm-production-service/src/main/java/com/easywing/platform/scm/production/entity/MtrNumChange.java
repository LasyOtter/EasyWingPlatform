package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MtrNumChange 实体
 * <p>
 * 对应表 <code>PDC_MtrNumChange</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_MtrNumChange")
public class MtrNumChange extends ScmBaseEntity {

    /**
     * CostAccountHeadId
     */
    @TableField("CostAccountHeadId")
    private String costAccountHeadId;

    /**
     * CostAccountLineId
     */
    @TableField("CostAccountLineId")
    private String costAccountLineId;

    /**
     * IsSyncItemBom
     */
    @TableField("IsSyncItemBom")
    private Boolean isSyncItemBom;

    /**
     * NewUseNum
     */
    @TableField("NewUseNum")
    private Double newUseNum;

}

