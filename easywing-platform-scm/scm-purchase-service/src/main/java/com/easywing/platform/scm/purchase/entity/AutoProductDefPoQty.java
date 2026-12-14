package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * AutoProductDefPoQty 实体
 * <p>
 * 对应表 <code>PO_AutoProductDefPoQty</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("PO_AutoProductDefPoQty")
public class AutoProductDefPoQty implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * ItemClass
     */
    @TableField("ItemClass")
    private String itemClass;

    /**
     * ItemClassDesc
     */
    @TableField("ItemClassDesc")
    private String itemClassDesc;

    /**
     * Season
     */
    @TableField("Season")
    private String season;

    /**
     * NewDateBegin
     */
    @TableField("NewDateBegin")
    private LocalDateTime newDateBegin;

    /**
     * NewDateEnd
     */
    @TableField("NewDateEnd")
    private LocalDateTime newDateEnd;

    /**
     * NewDateBeginNum
     */
    @TableField("NewDateBeginNum")
    private Integer newDateBeginNum;

    /**
     * NewDateEndNum
     */
    @TableField("NewDateEndNum")
    private Integer newDateEndNum;

    /**
     * NewPriceBegin
     */
    @TableField("NewPriceBegin")
    private Double newPriceBegin;

    /**
     * NewPriceEnd
     */
    @TableField("NewPriceEnd")
    private Double newPriceEnd;

    /**
     * CostPriceBegin
     */
    @TableField("CostPriceBegin")
    private Double costPriceBegin;

    /**
     * CostPriceEnd
     */
    @TableField("CostPriceEnd")
    private Double costPriceEnd;

    /**
     * PoQty
     */
    @TableField("PoQty")
    private Integer poQty;

    /**
     * IsDef
     */
    @TableField("IsDef")
    private Boolean isDef;

    /**
     * FromSourceText
     */
    @TableField("FromSourceText")
    private String fromSourceText;

    /**
     * CreateBy
     */
    @TableField("CreateBy")
    private String createBy;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * 品类
     */
    @TableField("品类")
    private String 品类;

    /**
     * 品类说明
     */
    @TableField("品类说明")
    private String 品类说明;

    /**
     * 春1
     */
    @TableField("春1")
    private String 春1;

    /**
     * 春2
     */
    @TableField("春2")
    private String 春2;

    /**
     * 春3
     */
    @TableField("春3")
    private String 春3;

    /**
     * 春4
     */
    @TableField("春4")
    private String 春4;

    /**
     * 春款价格指导
     */
    @TableField("春款价格指导")
    private String 春款价格指导;

    /**
     * 夏1
     */
    @TableField("夏1")
    private String 夏1;

    /**
     * 夏2
     */
    @TableField("夏2")
    private String 夏2;

    /**
     * 夏3
     */
    @TableField("夏3")
    private String 夏3;

    /**
     * 夏4
     */
    @TableField("夏4")
    private String 夏4;

    /**
     * 夏款价格指导
     */
    @TableField("夏款价格指导")
    private String 夏款价格指导;

    /**
     * 秋1
     */
    @TableField("秋1")
    private String 秋1;

    /**
     * 秋2
     */
    @TableField("秋2")
    private String 秋2;

    /**
     * 秋3
     */
    @TableField("秋3")
    private String 秋3;

    /**
     * 秋4
     */
    @TableField("秋4")
    private String 秋4;

    /**
     * 秋款价格指导
     */
    @TableField("秋款价格指导")
    private String 秋款价格指导;

    /**
     * 冬1
     */
    @TableField("冬1")
    private String 冬1;

    /**
     * 冬2
     */
    @TableField("冬2")
    private String 冬2;

    /**
     * 冬3
     */
    @TableField("冬3")
    private String 冬3;

    /**
     * 冬4
     */
    @TableField("冬4")
    private String 冬4;

    /**
     * 冬款价格指导
     */
    @TableField("冬款价格指导")
    private String 冬款价格指导;

    /**
     * 成本价限制
     */
    @TableField("成本价限制")
    private String 成本价限制;

    /**
     * 季节
     */
    @TableField("季节")
    private String 季节;

    /**
     * 上新日期
     */
    @TableField("上新日期")
    private String 上新日期;

    /**
     * 默认下单量
     */
    @TableField("默认下单量")
    private String 默认下单量;

    /**
     * 季节排除
     */
    @TableField("季节排除")
    private String 季节排除;

    /**
     * 季节款价格指导
     */
    @TableField("季节款价格指导")
    private String 季节款价格指导;

}

