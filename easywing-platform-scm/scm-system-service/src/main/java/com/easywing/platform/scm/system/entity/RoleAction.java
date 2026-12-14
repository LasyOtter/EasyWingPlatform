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
 * RoleAction 实体
 * <p>
 * 对应表 <code>SYS_RoleAction</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_RoleAction")
public class RoleAction implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * RoleId
     */
    @TableField("RoleId")
    private Integer roleId;

    /**
     * PermissionId
     */
    @TableField("PermissionId")
    private Integer permissionId;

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
     * PageId
     */
    @TableField("PageId")
    private Integer pageId;

    /**
     * ActionId
     */
    @TableField("ActionId")
    private Integer actionId;

}

