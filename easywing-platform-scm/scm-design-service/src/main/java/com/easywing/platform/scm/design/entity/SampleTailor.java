package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * SampleTailor 实体
 * <p>
 * 对应表 <code>DS_SampleTailor</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_SampleTailor")
public class SampleTailor extends ScmBaseEntity {

    /**
     * SampleOrderId
     */
    @TableField("SampleOrderId")
    private String sampleOrderId;

    /**
     * ReceiveEmbroiderDate
     */
    @TableField("ReceiveEmbroiderDate")
    private LocalDateTime receiveEmbroiderDate;

    /**
     * TailorDate
     */
    @TableField("TailorDate")
    private LocalDateTime tailorDate;

    /**
     * TailorUser
     */
    @TableField("TailorUser")
    private String tailorUser;

    /**
     * CompleteNum
     */
    @TableField("CompleteNum")
    private Integer completeNum;

    /**
     * TailorUnitPrice
     */
    @TableField("TailorUnitPrice")
    private Double tailorUnitPrice;

    /**
     * ToCostDate
     */
    @TableField("ToCostDate")
    private LocalDateTime toCostDate;

    /**
     * ToDesignDate
     */
    @TableField("ToDesignDate")
    private LocalDateTime toDesignDate;

    /**
     * CompleteDate
     */
    @TableField("CompleteDate")
    private LocalDateTime completeDate;

    /**
     * TailorRemark
     */
    @TableField("TailorRemark")
    private String tailorRemark;

    /**
     * ComleteStatus
     */
    @TableField("ComleteStatus")
    private Integer comleteStatus;

    /**
     * JxMonth
     */
    @TableField("JxMonth")
    private LocalDateTime jxMonth;

    /**
     * JxAmt
     */
    @TableField("JxAmt")
    private Double jxAmt;

}

