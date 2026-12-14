package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * PreparePaperMarker 实体
 * <p>
 * 对应表 <code>PDC_PreparePaperMarker</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_PreparePaperMarker")
public class PreparePaperMarker extends ScmBaseEntity {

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
     * CheckDate
     */
    @TableField("CheckDate")
    private LocalDateTime checkDate;

    /**
     * PaperUser
     */
    @TableField("PaperUser")
    private String paperUser;

    /**
     * Grader
     */
    @TableField("Grader")
    private String grader;

    /**
     * GradingCompleteDate
     */
    @TableField("GradingCompleteDate")
    private LocalDateTime gradingCompleteDate;

    /**
     * MarkerUser
     */
    @TableField("MarkerUser")
    private String markerUser;

    /**
     * MarkerCompleteDate
     */
    @TableField("MarkerCompleteDate")
    private LocalDateTime markerCompleteDate;

    /**
     * ToMarkerDate
     */
    @TableField("ToMarkerDate")
    private LocalDateTime toMarkerDate;

}

