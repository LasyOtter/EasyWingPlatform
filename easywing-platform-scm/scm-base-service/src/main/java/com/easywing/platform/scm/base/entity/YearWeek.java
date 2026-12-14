package com.easywing.platform.scm.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * BASE_YearWeek 日历周表（无主键，只读）
 * <p>无主键/只读视图建模：禁止 ASSIGN_UUID 插入，仅供查询（BaseMapper.selectList/selectPage）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@TableName("BASE_YearWeek")
public class YearWeek implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** BeginDate */
    @TableField("BeginDate")
    private LocalDateTime beginDate;

    /** EndDate */
    @TableField("EndDate")
    private LocalDateTime endDate;

    /** WeekIndex */
    @TableField("WeekIndex")
    private Integer weekIndex;

    /** WeekName */
    @TableField("WeekName")
    private String weekName;

    /** WeekName2 */
    @TableField("WeekName2")
    private String weekName2;

    /** WeekName3 */
    @TableField("WeekName3")
    private String weekName3;

    /** WeekYear */
    @TableField("WeekYear")
    private Integer weekYear;

    /** DayNum */
    @TableField("DayNum")
    private Integer dayNum;
}
