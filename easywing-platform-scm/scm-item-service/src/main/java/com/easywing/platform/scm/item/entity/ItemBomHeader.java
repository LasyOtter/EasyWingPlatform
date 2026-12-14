package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemBomHeader 实体
 * <p>
 * 对应表 <code>DS_ItemBomHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemBomHeader")
public class ItemBomHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * ItemSkcId
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * MtrSizeMaterielId
     */
    @TableField("MtrSizeMaterielId")
    private String mtrSizeMaterielId;

    /**
     * MtrSizeMaterielId2
     */
    @TableField("MtrSizeMaterielId2")
    private String mtrSizeMaterielId2;

    /**
     * MtrPackAccessoryId
     */
    @TableField("MtrPackAccessoryId")
    private String mtrPackAccessoryId;

}

