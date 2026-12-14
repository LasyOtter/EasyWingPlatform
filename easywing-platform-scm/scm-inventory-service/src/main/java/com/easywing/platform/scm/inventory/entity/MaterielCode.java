package com.easywing.platform.scm.inventory.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 物料编码 实体
 * <p>
 * 对应表 <code>MTR_MaterielCode</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("MTR_MaterielCode")
public class MaterielCode extends ScmBaseEntity {

    /**
     * MtrId
     */
    @TableField("MtrId")
    private String mtrId;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * ItemName
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * DefaultVdMtrId
     */
    @TableField("DefaultVdMtrId")
    private String defaultVdMtrId;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * MtrOldCode
     */
    @TableField("MtrOldCode")
    private String mtrOldCode;

    /**
     * IsReserveMtr
     */
    @TableField("IsReserveMtr")
    private Boolean isReserveMtr;

    /**
     * S_DevPrice
     */
    @TableField("S_DevPrice")
    @JsonProperty("sDevPrice")
    private Double sDevPrice;

}

