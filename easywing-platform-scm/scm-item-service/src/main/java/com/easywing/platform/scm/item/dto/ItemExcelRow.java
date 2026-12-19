package com.easywing.platform.scm.item.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 商品批量导入 Excel 行
 * <p>
 * 列顺序对应导入模板，表头为中文列名。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class ItemExcelRow {

    @ExcelProperty("款号")
    private String itemSkc;

    @ExcelProperty("商品名称")
    private String itemName;

    @ExcelProperty("商品分类")
    private String sItemClass;

    @ExcelProperty("采购年份")
    private String poYear;

    @ExcelProperty("季节")
    private String seasonMidAttr;

    @ExcelProperty("吊牌价")
    private Double tagPrice;

    @ExcelProperty("标准价")
    private Double standardPrice;

    @ExcelProperty("一口价")
    private Double onePrice;
}
