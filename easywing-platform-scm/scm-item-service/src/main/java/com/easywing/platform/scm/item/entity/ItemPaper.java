package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPaper 实体
 * <p>
 * 对应表 <code>DS_ItemPaper</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemPaper")
public class ItemPaper extends ScmBaseEntity {

    /**
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * ItemPaperFilePath
     */
    @TableField("ItemPaperFilePath")
    private String itemPaperFilePath;

    /**
     * ItemPaperFileName
     */
    @TableField("ItemPaperFileName")
    private String itemPaperFileName;

}

