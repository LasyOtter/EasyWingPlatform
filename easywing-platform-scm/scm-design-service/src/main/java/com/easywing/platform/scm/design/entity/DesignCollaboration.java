package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设计协同 实体
 * <p>
 * 对应表 <code>DS_DesignCollaboration</code>（Task 30 设计协同，scm-schema.sql 已建表）。
 * 记录设计档案上的协同评论/回复/@提及动态，按时间倒序形成协同动态时间线。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignCollaboration")
public class DesignCollaboration extends ScmBaseEntity {

    /**
     * 设计档案Id（DS_Design.Id）
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 协同成员编码（操作人）
     */
    @TableField("MemberCode")
    private String memberCode;

    /**
     * 协同成员名称
     */
    @TableField("MemberName")
    private String memberName;

    /**
     * 评论/回复内容
     */
    @TableField("Content")
    private String content;

    /**
     * 回复目标评论Id（空=顶级评论）
     */
    @TableField("ReplyToId")
    private String replyToId;

    /**
     * 被@成员编码（逗号分隔多个）
     */
    @TableField("MentionUser")
    private String mentionUser;

    /**
     * 是否已读
     */
    @TableField("IsRead")
    private Boolean isRead;

}
