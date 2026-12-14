package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * 样品管理 实体
 * <p>
 * 对应表 <code>DS_Sample</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_Sample")
public class Sample extends ScmBaseEntity {

    /**
     * SampleNo
     */
    @TableField("SampleNo")
    private String sampleNo;

    /**
     * SampleSource
     */
    @TableField("SampleSource")
    private String sampleSource;

    /**
     * SampleCategory
     */
    @TableField("SampleCategory")
    private String sampleCategory;

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * DesignCode
     */
    @TableField("DesignCode")
    private String designCode;

    /**
     * ColorId
     */
    @TableField("ColorId")
    private String colorId;

    /**
     * StyleType1
     */
    @TableField("StyleType1")
    private String styleType1;

    /**
     * StyleType2
     */
    @TableField("StyleType2")
    private String styleType2;

    /**
     * StyleType3
     */
    @TableField("StyleType3")
    private String styleType3;

    /**
     * WarehouseId
     */
    @TableField("WarehouseId")
    private String warehouseId;

    /**
     * SampleStatus
     */
    @TableField("SampleStatus")
    private Integer sampleStatus;

}

