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
 * ErrLog 实体
 * <p>
 * 对应表 <code>SYS_ErrLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("SYS_ErrLog")
public class ErrLog implements Serializable {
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
     * UrlRef
     */
    @TableField("UrlRef")
    private String urlRef;

    /**
     * Flag
     */
    @TableField("Flag")
    private String flag;

    /**
     * Message
     */
    @TableField("Message")
    private String message;

    /**
     * Details
     */
    @TableField("Details")
    private String details;

    /**
     * OtherMsg
     */
    @TableField("OtherMsg")
    private String otherMsg;

    /**
     * CreatedOn
     */
    @TableField("CreatedOn")
    private LocalDateTime createdOn;

}

