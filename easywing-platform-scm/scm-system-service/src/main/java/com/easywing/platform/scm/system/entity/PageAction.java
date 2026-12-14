package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * PageAction 实体
 * <p>
 * 对应表 <code>SYS_PageAction</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_PageAction")
public class PageAction implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * Name
     */
    @TableField("Name")
    private String name;

    /**
     * ActionCode
     */
    @TableField("ActionCode")
    private String actionCode;

    /**
     * IsShow
     */
    @TableField("IsShow")
    private Boolean isShow;

    /**
     * ActionType
     */
    @TableField("ActionType")
    private Integer actionType;

    /**
     * PageId
     */
    @TableField("PageId")
    private Integer pageId;

    /**
     * Rank
     */
    @TableField("Rank")
    private Integer rank;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreatedBy
     */
    @TableField("CreatedBy")
    private Integer createdBy;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * UpdatedBy
     */
    @TableField("UpdatedBy")
    private Integer updatedBy;

    /**
     * UpdatedOn
     */
    @TableField("UpdatedOn")
    private LocalDateTime updatedOn;

    /**
     * PageName
     */
    @TableField("PageName")
    private String pageName;

}

