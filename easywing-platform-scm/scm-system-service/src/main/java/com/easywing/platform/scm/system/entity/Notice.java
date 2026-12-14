package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmIntIdEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Notice 实体
 * <p>
 * 对应表 <code>SYS_Notice</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_Notice")
public class Notice extends ScmIntIdEntity {

    /**
     * NoticeTitle
     */
    @TableField("NoticeTitle")
    private String noticeTitle;

    /**
     * NoticeContent
     */
    @TableField("NoticeContent")
    private String noticeContent;

    /**
     * NoticeContentEdit
     */
    @TableField("NoticeContentEdit")
    private String noticeContentEdit;

    /**
     * IsPublish
     */
    @TableField("IsPublish")
    private Boolean isPublish;

    /**
     * Pageview
     */
    @TableField("Pageview")
    private Integer pageview;

    /**
     * PublishDate
     */
    @TableField("PublishDate")
    private LocalDateTime publishDate;

    /**
     * PublishBy
     */
    @TableField("PublishBy")
    private String publishBy;

    /**
     * PublishDateLast
     */
    @TableField("PublishDateLast")
    private LocalDateTime publishDateLast;

    /**
     * PublishByLast
     */
    @TableField("PublishByLast")
    private String publishByLast;

}

