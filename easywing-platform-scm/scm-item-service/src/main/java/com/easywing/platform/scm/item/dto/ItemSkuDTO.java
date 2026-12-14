package com.easywing.platform.scm.item.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.item.entity.ItemSkc;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * ItemSkuDTO（API 文档 §13，数据库表 `DS_ItemSkc`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ItemSkuDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** ItemSpu */
    private String itemSpu;

    /** ItemSkc */
    private String itemSkc;

    /** ItemName */
    private String itemName;

    /** ItemTitle */
    private String itemTitle;

    /** Positioning */
    private String positioning;

    /** TagPrice */
    private Double tagPrice;

    /** StandardPrice */
    private Double standardPrice;

    /** OnePrice */
    private Double onePrice;

    /** SizeGroup */
    private String sizeGroup;

    /** ItemSkcImagePath */
    private String itemSkcImagePath;

    /** 实体 -> DTO（§13 字段映射） */
    public static ItemSkuDTO fromEntity(ItemSkc e) {
        if (e == null) {
            return null;
        }
        ItemSkuDTO d = new ItemSkuDTO();
        d.setId(e.getId());
        d.setItemSpu(e.getItemSpu());
        d.setItemSkc(e.getItemSkc());
        d.setItemName(e.getItemName());
        d.setItemTitle(e.getItemTitle());
        d.setPositioning(e.getPositioning());
        d.setTagPrice(e.getTagPrice());
        d.setStandardPrice(e.getStandardPrice());
        d.setOnePrice(e.getOnePrice());
        d.setSizeGroup(e.getSizeGroup());
        d.setItemSkcImagePath(e.getItemSkcImagePath());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
