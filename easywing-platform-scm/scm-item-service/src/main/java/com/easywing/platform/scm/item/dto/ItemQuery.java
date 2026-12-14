package com.easywing.platform.scm.item.dto;

import com.easywing.platform.scm.common.api.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品查询参数
 * <p>
 * 在分页参数基础上扩展商品多条件筛选（查询中心 Task 20）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ItemQuery extends PageQuery {

    /** 款号（模糊） */
    private String itemSkc;

    /** 商品名称（模糊） */
    private String itemName;

    /** 商品分类 */
    private String sItemClass;

    /** 采购年份 */
    private String poYear;

    /** 季节（中属性） */
    private String seasonMidAttr;

    /** 审核状态（DRAFT/PENDING/APPROVED/REJECTED） */
    private String itemStatus;

    /** 上/下架 */
    private Boolean enabled;

    /** 吊牌价下限 */
    private Double minPrice;

    /** 吊牌价上限 */
    private Double maxPrice;

    /** 批量款号（逗号/换行分隔） */
    private String skuCodes;
}
