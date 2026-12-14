package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * PrepareTechData 实体
 * <p>
 * 对应表 <code>PDC_PrepareTechData</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_PrepareTechData")
public class PrepareTechData extends ScmBaseEntity {

    /**
     * PoItemSkcId
     */
    @TableField("PoItemSkcId")
    private String poItemSkcId;

    /**
     * PoProductLineId
     */
    @TableField("PoProductLineId")
    private String poProductLineId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * ItemSkcId
     */
    @TableField("ItemSkcId")
    private String itemSkcId;

    /**
     * PrepareStatus
     */
    @TableField("PrepareStatus")
    private String prepareStatus;

    /**
     * ReceiveDataDate
     */
    @TableField("ReceiveDataDate")
    private LocalDateTime receiveDataDate;

    /**
     * SampleWeight
     */
    @TableField("SampleWeight")
    private Double sampleWeight;

    /**
     * TechUser
     */
    @TableField("TechUser")
    private String techUser;

    /**
     * PdcSampleDate
     */
    @TableField("PdcSampleDate")
    private LocalDateTime pdcSampleDate;

    /**
     * PdcSampleNum
     */
    @TableField("PdcSampleNum")
    private String pdcSampleNum;

    /**
     * TakeOutDataDate
     */
    @TableField("TakeOutDataDate")
    private LocalDateTime takeOutDataDate;

}

