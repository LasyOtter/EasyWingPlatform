package com.easywing.platform.scm.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.io.Serial;
import java.io.Serializable;

/**
 * MenuVisitLog 实体
 * <p>
 * 对应表 <code>SYS_MenuVisitLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_MenuVisitLog")
public class MenuVisitLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

    /**
     * MenuId
     */
    @TableField("MenuId")
    private Integer menuId;

    /**
     * MenuName
     */
    @TableField("MenuName")
    private String menuName;

    /**
     * UserId
     */
    @TableField("UserId")
    private Integer userId;

    /**
     * UserName
     */
    @TableField("UserName")
    private String userName;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * IP
     */
    @TableField("IP")
    @JsonProperty("iP")
    private String iP;

    /**
     * HostName
     */
    @TableField("HostName")
    private String hostName;

    /**
     * MenuName_RT
     */
    @TableField("MenuName_RT")
    private String menuNameRT;

    /**
     * MenuName_Parent
     */
    @TableField("MenuName_Parent")
    private String menuNameParent;

    /**
     * MenuName_Parent_Top
     */
    @TableField("MenuName_Parent_Top")
    private String menuNameParentTop;

    /**
     * Count
     */
    @TableField("Count")
    private Integer count;

}

