package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * HelpDoc 实体
 * <p>
 * 对应表 <code>SYS_HelpDoc</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SYS_HelpDoc")
public class HelpDoc extends ScmBaseEntity {

    /**
     * PageCode
     */
    @TableField("PageCode")
    private String pageCode;

    /**
     * DocCategory
     */
    @TableField("DocCategory")
    private String docCategory;

    /**
     * DocTitle
     */
    @TableField("DocTitle")
    private String docTitle;

    /**
     * DocContent
     */
    @TableField("DocContent")
    private String docContent;

    /**
     * DocContentEdit
     */
    @TableField("DocContentEdit")
    private String docContentEdit;

    /**
     * IsPublish
     */
    @TableField("IsPublish")
    private Boolean isPublish;

    /**
     * PageView
     */
    @TableField("PageView")
    private Integer pageView;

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

    /**
     * DocRemark
     */
    @TableField("DocRemark")
    private String docRemark;

}

