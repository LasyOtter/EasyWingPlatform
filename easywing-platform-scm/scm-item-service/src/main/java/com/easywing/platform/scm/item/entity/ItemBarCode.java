package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemBarCode 实体
 * <p>
 * 对应表 <code>DS_ItemBarCode</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemBarCode")
public class ItemBarCode extends ScmBaseEntity {

    /**
     * ItemSkc
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * ItemSku
     */
    @TableField("ItemSku")
    private String itemSku;

    /**
     * ItemBarCode
     */
    @TableField("ItemBarCode")
    private String itemBarCode;

    /**
     * GuiGe
     */
    @TableField("GuiGe")
    private String guiGe;

    /**
     * Msg
     */
    @TableField("Msg")
    private String msg;

}

