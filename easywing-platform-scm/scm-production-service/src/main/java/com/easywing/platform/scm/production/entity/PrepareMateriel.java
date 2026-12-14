package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * PrepareMateriel 实体
 * <p>
 * 对应表 <code>PDC_PrepareMateriel</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_PrepareMateriel")
public class PrepareMateriel extends ScmBaseEntity {

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * PrepareStatus
     */
    @TableField("PrepareStatus")
    private String prepareStatus;

    /**
     * IsMtrTimeValid
     */
    @TableField("IsMtrTimeValid")
    private Boolean isMtrTimeValid;

    /**
     * IsMtrPriceValid
     */
    @TableField("IsMtrPriceValid")
    private Boolean isMtrPriceValid;

}

