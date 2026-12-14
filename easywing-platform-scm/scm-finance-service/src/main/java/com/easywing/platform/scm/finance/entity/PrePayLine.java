package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * PrePayLine 实体
 * <p>
 * 对应表 <code>FNC_PrePayLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_PrePayLine")
public class PrePayLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * PreStyle
     */
    @TableField("PreStyle")
    private String preStyle;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * SkcCode
     */
    @TableField("SkcCode")
    private String skcCode;

    /**
     * PrePayPer
     */
    @TableField("PrePayPer")
    private BigDecimal prePayPer;

    /**
     * PrePayAmt
     */
    @TableField("PrePayAmt")
    private BigDecimal prePayAmt;

    /**
     * IsHandSettle
     */
    @TableField("IsHandSettle")
    private Boolean isHandSettle;

    /**
     * HandSettleRemark
     */
    @TableField("HandSettleRemark")
    private String handSettleRemark;

    /**
     * HandSettleModifyBy
     */
    @TableField("HandSettleModifyBy")
    private String handSettleModifyBy;

    /**
     * HandSettleModifyDate
     */
    @TableField("HandSettleModifyDate")
    private LocalDateTime handSettleModifyDate;

}

