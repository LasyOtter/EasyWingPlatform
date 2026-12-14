package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 商品 SKC 实体
 * <p>
 * 对应表 <code>DS_ItemSkc</code>（36 字段）。审计与扩展字段继承自 {@link ScmBaseEntity}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemSkc")
public class ItemSkc extends ScmBaseEntity {

    /**
     * 是否启用（上/下架）
     */
    @TableField("IsEnabled")
    private Boolean enabled;

    /**
     * 审核状态（DRAFT/PENDING/APPROVED/REJECTED）
     */
    @TableField("ItemStatus")
    private String itemStatus;

    /**
     * 商品 SPU
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * 商品 SKC
     */
    @TableField("ItemSkc")
    private String itemSkc;

    /**
     * 商品名称
     */
    @TableField("ItemName")
    private String itemName;

    /**
     * 商品标题
     */
    @TableField("ItemTitle")
    private String itemTitle;

    /**
     * 定位
     */
    @TableField("Positioning")
    private String positioning;

    /**
     * 上新日期
     */
    @TableField("NewDate")
    private LocalDateTime newDate;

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
     * 尺码组
     */
    @TableField("SizeGroup")
    private String sizeGroup;

    /**
     * 季节预属性
     */
    @TableField("SeasonPreAttr")
    private String seasonPreAttr;

    /**
     * 季节中属性
     */
    @TableField("SeasonMidAttr")
    private String seasonMidAttr;

    /**
     * 上新日期变更
     */
    @TableField("NewDateChange")
    private LocalDateTime newDateChange;

    /**
     * 实际上新日期
     */
    @TableField("NewDateActual")
    private LocalDateTime newDateActual;

    /**
     * 渠道分类
     */
    @TableField("ChannelCategory")
    private String channelCategory;

    /**
     * 商品单位
     */
    @TableField("ItemUnit")
    private String itemUnit;

    /**
     * 外部商品 SPU
     */
    @TableField("OutsideItemSpu")
    private String outsideItemSpu;

    /**
     * 采购年份
     */
    @TableField("PoYear")
    private String poYear;

    /**
     * 商品图片路径
     */
    @TableField("ItemSkcImagePath")
    private String itemSkcImagePath;

    /**
     * 二次工艺供应商
     */
    @TableField("S_SecProcessVd")
    @JsonProperty("sSecProcessVd")
    private String sSecProcessVd;

    /**
     * 商品分类
     */
    @TableField("S_ItemClass")
    @JsonProperty("sItemClass")
    private String sItemClass;

    /**
     * 设计档案 ID（DsId）
     * <p>原系统 DS_ItemSkc 字段，商品与设计一对一绑定；
     * 送检清单推导（PDC/MtrOutCheck/Reg）依赖此字段，重写版曾遗漏。
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 颜色 ID（ColorId）
     * <p>原系统 DS_ItemSkc 字段，商品与颜色绑定；与 DsId 共同定位 BOM/技术属性。
     */
    @TableField("ColorId")
    private String colorId;
}
