package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品价格历史 实体
 * <p>
 * 对应表 <code>DS_ItemSkcPrice</code>。记录商品每次改价的价格快照与原因，供追溯。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemSkcPrice")
public class ItemSkcPrice extends ScmBaseEntity {

    /**
     * 关联商品 Id
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * 款号快照
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * 标准价
     */
    @TableField("StandardPrice")
    private Double standardPrice;

    /**
     * 标准价 2
     */
    @TableField("StandardPrice2")
    private Double standardPrice2;

    /**
     * 一口价
     */
    @TableField("OnePrice")
    private Double onePrice;

    /**
     * 吊牌价
     */
    @TableField("TagPrice")
    private Double tagPrice;

    /**
     * 吊牌价（下）
     */
    @TableField("TagPriceUnder")
    private Double tagPriceUnder;

    /**
     * 改价原因
     */
    @TableField("Reason")
    private String reason;
}
