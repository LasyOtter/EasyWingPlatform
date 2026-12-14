package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * VendorSum 实体
 * <p>
 * 对应表 <code>VD_VendorSum</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("VD_VendorSum")
public class VendorSum extends ScmBaseEntity {

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * MtrPoAmtTotal
     */
    @TableField("MtrPoAmtTotal")
    private Double mtrPoAmtTotal;

    /**
     * MtrPoAmtTotalCurM
     */
    @TableField("MtrPoAmtTotalCurM")
    private Double mtrPoAmtTotalCurM;

    /**
     * MtrPoAmtTotal1M
     */
    @TableField("MtrPoAmtTotal1M")
    private Double mtrPoAmtTotal1M;

    /**
     * MtrPoAmtTotal1Y
     */
    @TableField("MtrPoAmtTotal1Y")
    private Double mtrPoAmtTotal1Y;

    /**
     * MtrPoMtrSpuCountTotal
     */
    @TableField("MtrPoMtrSpuCountTotal")
    private Integer mtrPoMtrSpuCountTotal;

    /**
     * MtrPoAmtTotalPre1stM
     */
    @TableField("MtrPoAmtTotalPre1stM")
    private Double mtrPoAmtTotalPre1stM;

    /**
     * MtrPoMtrSkcCountTotal
     */
    @TableField("MtrPoMtrSkcCountTotal")
    private Integer mtrPoMtrSkcCountTotal;

    /**
     * MtrPoFirstDate
     */
    @TableField("MtrPoFirstDate")
    private LocalDateTime mtrPoFirstDate;

    /**
     * MtrPoAmtTotal6M
     */
    @TableField("MtrPoAmtTotal6M")
    private Double mtrPoAmtTotal6M;

}

