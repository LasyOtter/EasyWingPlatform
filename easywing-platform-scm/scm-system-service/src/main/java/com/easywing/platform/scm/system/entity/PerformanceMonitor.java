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
 * PerformanceMonitor 实体
 * <p>
 * 对应表 <code>SYS_PerformanceMonitor</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_PerformanceMonitor")
public class PerformanceMonitor implements Serializable {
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
     * Url
     */
    @TableField("Url")
    private String url;

    /**
     * Url2
     */
    @TableField("Url2")
    private String url2;

    /**
     * UrlRef
     */
    @TableField("UrlRef")
    private String urlRef;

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

    /**
     * BeginDate
     */
    @TableField("BeginDate")
    private LocalDateTime beginDate;

    /**
     * EndDate
     */
    @TableField("EndDate")
    private LocalDateTime endDate;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

    /**
     * SpendMillisecond
     */
    @TableField("SpendMillisecond")
    private String spendMillisecond;

    /**
     * Params
     */
    @TableField("Params")
    private String params;

    /**
     * RequestType
     */
    @TableField("RequestType")
    private String requestType;

    /**
     * IsAjax
     */
    @TableField("IsAjax")
    private Boolean isAjax;

}

