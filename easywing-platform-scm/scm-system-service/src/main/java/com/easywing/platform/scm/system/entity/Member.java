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
 * 用户管理 实体
 * <p>
 * 对应表 <code>SYS_Member</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_Member")
public class Member implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * UserName
     */
    @TableField("UserName")
    private String userName;

    /**
     * Password
     */
    @TableField("Password")
    private String password;

    /**
     * FullName
     */
    @TableField("FullName")
    private String fullName;

    /**
     * FullNameShort
     */
    @TableField("FullNameShort")
    private String fullNameShort;

    /**
     * IsEnabled
     */
    @TableField("IsEnabled")
    private Boolean isEnabled;

    /**
     * IsSuper
     */
    @TableField("IsSuper")
    private Boolean isSuper;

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
     * IsModifyPwd
     */
    @TableField("IsModifyPwd")
    private Boolean isModifyPwd;

    /**
     * OrgId
     */
    @TableField("OrgId")
    private Integer orgId;

    /**
     * OrgName
     */
    @TableField("OrgName")
    private String orgName;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * DefaultLoginOrgId
     */
    @TableField("DefaultLoginOrgId")
    private Integer defaultLoginOrgId;

    /**
     * VdId
     */
    @TableField("VdId")
    private String vdId;

    /**
     * LastLoginDate
     */
    @TableField("LastLoginDate")
    private LocalDateTime lastLoginDate;

    /**
     * LastLoginFlag
     */
    @TableField("LastLoginFlag")
    private String lastLoginFlag;

    /**
     * LastPsnFlag
     */
    @TableField("LastPsnFlag")
    private String lastPsnFlag;

    /**
     * DesignerIdtfCode
     */
    @TableField("DesignerIdtfCode")
    private String designerIdtfCode;

    /**
     * DesignerIdtfCode2
     */
    @TableField("DesignerIdtfCode2")
    private String designerIdtfCode2;

    /**
     * UserId
     */
    @TableField("UserId")
    private Integer userId;

    /**
     * RoleId
     */
    @TableField("RoleId")
    private String roleId;

    /**
     * RoleName
     */
    @TableField("RoleName")
    private String roleName;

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
     * ActionAlias
     */
    @TableField("ActionAlias")
    private String actionAlias;

    /**
     * ActionCode
     */
    @TableField("ActionCode")
    private String actionCode;

    /**
     * Url
     */
    @TableField("Url")
    private String url;

}

