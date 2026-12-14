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
 * FlowConfig 实体
 * <p>
 * 对应表 <code>SYS_FlowConfig</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_FlowConfig")
public class FlowConfig implements Serializable {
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
     * Flag
     */
    @TableField("Flag")
    private String flag;

    /**
     * Desc
     */
    @TableField("`Desc`")
    private String desc;

    /**
     * Level
     */
    @TableField("Level")
    private Integer level;

    /**
     * Level1User
     */
    @TableField("Level1User")
    private String level1User;

    /**
     * Level1Name
     */
    @TableField("Level1Name")
    private String level1Name;

    /**
     * Level2User
     */
    @TableField("Level2User")
    private String level2User;

    /**
     * Level2Name
     */
    @TableField("Level2Name")
    private String level2Name;

    /**
     * Level3User
     */
    @TableField("Level3User")
    private String level3User;

    /**
     * Level3Name
     */
    @TableField("Level3Name")
    private String level3Name;

    /**
     * Level4User
     */
    @TableField("Level4User")
    private String level4User;

    /**
     * Level4Name
     */
    @TableField("Level4Name")
    private String level4Name;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * CreatedBy
     */
    @TableField("CreatedBy")
    private String createdBy;

    /**
     * UpdatedOn
     */
    @TableField("UpdatedOn")
    private LocalDateTime updatedOn;

    /**
     * UpdatedBy
     */
    @TableField("UpdatedBy")
    private String updatedBy;

    /**
     * FlowFlag
     */
    @TableField("FlowFlag")
    private String flowFlag;

    /**
     * CurLevel
     */
    @TableField("CurLevel")
    private Integer curLevel;

    /**
     * TotalLevel
     */
    @TableField("TotalLevel")
    private Integer totalLevel;

    /**
     * AuditStatus
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * FlowInstanceId
     */
    @TableField("FlowInstanceId")
    private Integer flowInstanceId;

    /**
     * ToLevel
     */
    @TableField("ToLevel")
    private Integer toLevel;

    /**
     * Opinion
     */
    @TableField("Opinion")
    private String opinion;

}

