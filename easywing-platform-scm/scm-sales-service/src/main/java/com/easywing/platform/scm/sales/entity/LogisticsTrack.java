package com.easywing.platform.scm.sales.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 物流轨迹 实体
 * <p>
 * 对应表 <code>LogisticsTrack</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("LogisticsTrack")
public class LogisticsTrack extends ScmBaseEntity {

    /**
     * LogisticsId
     */
    @TableField("LogisticsId")
    private String logisticsId;

    /**
     * TrackTime
     */
    @TableField("TrackTime")
    private LocalDateTime trackTime;

    /**
     * Location
     */
    @TableField("Location")
    private String location;

    /**
     * TrackStatus
     */
    @TableField("TrackStatus")
    private String trackStatus;

    /**
     * Description
     */
    @TableField("Description")
    private String description;

    /**
     * Source
     */
    @TableField("Source")
    private String source;

}

