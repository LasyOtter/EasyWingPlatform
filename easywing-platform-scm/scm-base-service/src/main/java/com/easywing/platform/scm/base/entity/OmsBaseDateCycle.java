package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * OMS_BaseDateCycle 日期周期表（源 LBI.sllsky_dw.dbo.OMS_BaseDateCycle，本地只读副本，无主键）
 * <p>无主键/只读视图建模：禁止 ASSIGN_UUID 插入，仅供查询（BaseMapper.selectList/selectPage）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@TableName("OMS_BaseDateCycle")
public class OmsBaseDateCycle implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** ItemCategory */
    @TableField("ItemCategory")
    private String itemCategory;

    /** BeginDate */
    @TableField("BeginDate")
    private LocalDateTime beginDate;

    /** EndDate */
    @TableField("EndDate")
    private LocalDateTime endDate;

    /** EndDate2 */
    @TableField("EndDate2")
    private LocalDateTime endDate2;

    /** ItemIndex */
    @TableField("ItemIndex")
    private Integer itemIndex;

    /** ItemName */
    @TableField("ItemName")
    private String itemName;

    /** ItemName2 */
    @TableField("ItemName2")
    private String itemName2;

    /** ItemName3 */
    @TableField("ItemName3")
    private String itemName3;

    /** ItemYear */
    @TableField("ItemYear")
    private Integer itemYear;

    /** ItemMonth */
    @TableField("ItemMonth")
    private Integer itemMonth;

    /** DayNum */
    @TableField("DayNum")
    private Integer dayNum;

    /** CreateDate */
    @TableField("CreateDate")
    private LocalDateTime createDate;
}
