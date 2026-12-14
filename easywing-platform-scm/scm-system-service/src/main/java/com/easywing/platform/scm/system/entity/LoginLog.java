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
 * LoginLog 实体
 * <p>
 * 对应表 <code>SYS_LoginLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_LoginLog")
public class LoginLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;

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
     * LoginDate
     */
    @TableField("LoginDate")
    private LocalDateTime loginDate;

    /**
     * LoginIP
     */
    @TableField("LoginIP")
    private String loginIP;

    /**
     * Browser
     */
    @TableField("Browser")
    private String browser;

    /**
     * BrowserVer
     */
    @TableField("BrowserVer")
    private String browserVer;

    /**
     * HostName
     */
    @TableField("HostName")
    private String hostName;

    /**
     * OSName
     */
    @TableField("OSName")
    @JsonProperty("oSName")
    private String oSName;

    /**
     * UserAgent
     */
    @TableField("UserAgent")
    private String userAgent;

}

