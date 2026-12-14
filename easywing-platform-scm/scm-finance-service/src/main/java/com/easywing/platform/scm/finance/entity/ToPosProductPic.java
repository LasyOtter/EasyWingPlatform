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
 * ToPosProductPic 实体
 * <p>
 * 对应表 <code>LOG_ToPosProductPic</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("LOG_ToPosProductPic")
public class ToPosProductPic implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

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
     * ItemSpu
     */
    @TableField("ItemSpu")
    private String itemSpu;

    /**
     * ColorCode
     */
    @TableField("ColorCode")
    private String colorCode;

    /**
     * PicUrl
     */
    @TableField("PicUrl")
    private String picUrl;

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

