package com.easywing.platform.scm.item.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ItemPropItemClassCross 实体
 * <p>
 * 对应表 <code>DS_ItemPropItemClassCross</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_ItemPropItemClassCross")
public class ItemPropItemClassCross extends ScmBaseEntity {

    /**
     * StyleType2
     */
    @TableField("StyleType2")
    private String styleType2;

    /**
     * ItemClass
     */
    @TableField("ItemClass")
    private String itemClass;

    /**
     * ItemClassOfTM
     */
    @TableField("ItemClassOfTM")
    private String itemClassOfTM;

    /**
     * ItemClassOfVIP
     */
    @TableField("ItemClassOfVIP")
    private String itemClassOfVIP;

    /**
     * ItemPropId
     */
    @TableField("ItemPropId")
    private String itemPropId;

    /**
     * ItemPropName
     */
    @TableField("ItemPropName")
    private String itemPropName;

    /**
     * ItemPropNameOfTM
     */
    @TableField("ItemPropNameOfTM")
    private String itemPropNameOfTM;

    /**
     * ItemPropNameOfVIP
     */
    @TableField("ItemPropNameOfVIP")
    private String itemPropNameOfVIP;

    /**
     * IsReq
     */
    @TableField("IsReq")
    private Boolean isReq;

    /**
     * IsReqOfTM
     */
    @TableField("IsReqOfTM")
    private Boolean isReqOfTM;

    /**
     * IsReqOfVIP
     */
    @TableField("IsReqOfVIP")
    private Boolean isReqOfVIP;

    /**
     * DataType
     */
    @TableField("DataType")
    private String dataType;

    /**
     * DataTypeOfTM
     */
    @TableField("DataTypeOfTM")
    private String dataTypeOfTM;

    /**
     * DataTypeOfVIP
     */
    @TableField("DataTypeOfVIP")
    private String dataTypeOfVIP;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * RankNo
     */
    @TableField("RankNo")
    private Integer rankNo;

    /**
     * UpdRemark
     */
    @TableField("UpdRemark")
    private String updRemark;

}

