package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Holiday 实体
 * <p>
 * 对应表 <code>SYS_Holiday</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_Holiday")
public class Holiday extends ScmIntIdEntity {

    /**
     * HolidayDate
     */
    @TableField("HolidayDate")
    private LocalDateTime holidayDate;

    /**
     * HolidayName
     */
    @TableField("HolidayName")
    private String holidayName;

    /**
     * ChangeType
     */
    @TableField("ChangeType")
    private Integer changeType;

    /**
     * Eid
     */
    @TableField("Eid")
    private Integer eid;

}

