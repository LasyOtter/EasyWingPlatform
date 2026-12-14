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
 * ToPosProductHeader 实体
 * <p>
 * 对应表 <code>LOG_ToPosProductHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("LOG_ToPosProductHeader")
public class ToPosProductHeader implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * Flag
     */
    @TableField("Flag")
    private String flag;

    /**
     * Status
     */
    @TableField("Status")
    private Integer status;

    /**
     * ToContent
     */
    @TableField("ToContent")
    private String toContent;

    /**
     * ReturnContent
     */
    @TableField("ReturnContent")
    private String returnContent;

    /**
     * SynLog
     */
    @TableField("SynLog")
    private String synLog;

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

}

