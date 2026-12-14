package com.easywing.platform.scm.sales.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.sales.entity.LogisticsTrack;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * LogisticsTrackDTO（API 文档 §13，数据库表 `LogisticsTrack`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LogisticsTrackDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private String id;

    /** LogisticsId */
    private String logisticsId;

    /** TrackTime */
    private LocalDateTime trackTime;

    /** Location */
    private String location;

    /** TrackStatus */
    private String trackStatus;

    /** Description */
    private String description;

    /** Source */
    private String source;

    /** 实体 -> DTO（§13 字段映射） */
    public static LogisticsTrackDTO fromEntity(LogisticsTrack e) {
        if (e == null) {
            return null;
        }
        LogisticsTrackDTO d = new LogisticsTrackDTO();
        d.setId(e.getId());
        d.setLogisticsId(e.getLogisticsId());
        d.setTrackTime(e.getTrackTime());
        d.setLocation(e.getLocation());
        d.setTrackStatus(e.getTrackStatus());
        d.setDescription(e.getDescription());
        d.setSource(e.getSource());
        d.setCreatedBy(e.getCreateBy());
        d.setCreatedTime(e.getCreateDate());
        d.setUpdatedBy(e.getModifyBy());
        d.setUpdatedTime(e.getModifyDate());
        d.setRemark(e.getRemark());
        return d;
    }
}
