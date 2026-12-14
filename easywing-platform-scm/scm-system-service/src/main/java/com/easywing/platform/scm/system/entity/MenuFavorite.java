package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * MenuFavorite 实体
 * <p>
 * 对应表 <code>USER_MenuFavorite</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("USER_MenuFavorite")
public class MenuFavorite extends ScmIntIdEntity {

    /**
     * MenuId
     */
    @TableField("MenuId")
    private Integer menuId;

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * Rank
     */
    @TableField("Rank")
    private Integer rank;

}

