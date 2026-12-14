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
 * AuditHis 实体
 * <p>
 * 对应表 <code>SYS_AuditHis</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_AuditHis")
public class AuditHis implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * BsnId
     */
    @TableField("BsnId")
    private String bsnId;

    /**
     * PageId
     */
    @TableField("PageId")
    private Integer pageId;

    /**
     * AuditFlag
     */
    @TableField("AuditFlag")
    private String auditFlag;

    /**
     * AuditFlagSub
     */
    @TableField("AuditFlagSub")
    private String auditFlagSub;

    /**
     * CurActionId
     */
    @TableField("CurActionId")
    private Integer curActionId;

    /**
     * CurPermissionId
     */
    @TableField("CurPermissionId")
    private Integer curPermissionId;

    /**
     * CurPermissionActionCode
     */
    @TableField("CurPermissionActionCode")
    private String curPermissionActionCode;

    /**
     * ToActionId
     */
    @TableField("ToActionId")
    private Integer toActionId;

    /**
     * ToPermissionId
     */
    @TableField("ToPermissionId")
    private Integer toPermissionId;

    /**
     * ToPermissionActionCode
     */
    @TableField("ToPermissionActionCode")
    private String toPermissionActionCode;

    /**
     * Opinion
     */
    @TableField("Opinion")
    private String opinion;

    /**
     * IsLastStep
     */
    @TableField("IsLastStep")
    private Boolean isLastStep;

    /**
     * IsFirstStep
     */
    @TableField("IsFirstStep")
    private Boolean isFirstStep;

    /**
     * IsAutoStep
     */
    @TableField("IsAutoStep")
    private Boolean isAutoStep;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * CreateBy
     */
    @TableField("CreateBy")
    private String createBy;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * Att1
     */
    @TableField("Att1")
    private String att1;

    /**
     * Att2
     */
    @TableField("Att2")
    private String att2;

    /**
     * Att3
     */
    @TableField("Att3")
    private String att3;

    /**
     * PermissionId
     */
    @TableField("PermissionId")
    private Integer permissionId;

    /**
     * ActionId
     */
    @TableField("ActionId")
    private Integer actionId;

    /**
     * PageName
     */
    @TableField("PageName")
    private String pageName;

    /**
     * PageUrl
     */
    @TableField("PageUrl")
    private String pageUrl;

    /**
     * ActionName
     */
    @TableField("ActionName")
    private String actionName;

    /**
     * ActionAlias
     */
    @TableField("ActionAlias")
    private String actionAlias;

    /**
     * ActionCode
     */
    @TableField("ActionCode")
    private String actionCode;

}

