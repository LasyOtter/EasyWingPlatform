package com.easywing.platform.scm.finance.entity;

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
 * OMS对接日志 实体
 * <p>
 * 对应表 <code>LOG_OmsCall</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("LOG_OmsCall")
public class OmsCall implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Method
     */
    @TableField("Method")
    private String method;

    /**
     * RequestContent
     */
    @TableField("RequestContent")
    private String requestContent;

    /**
     * ReturnContent
     */
    @TableField("ReturnContent")
    private String returnContent;

    /**
     * IsSuccess
     */
    @TableField("IsSuccess")
    private Boolean isSuccess;

    /**
     * CreateBy
     */
    @TableField("CreateBy")
    private String createBy;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

    /**
     * CustomFlag
     */
    @TableField("CustomFlag")
    private String customFlag;

    /**
     * Version
     */
    @TableField("Version")
    private String version;

}

