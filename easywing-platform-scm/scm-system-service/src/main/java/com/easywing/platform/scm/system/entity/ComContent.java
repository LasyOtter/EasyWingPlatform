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
 * ComContent 实体
 * <p>
 * 对应表 <code>TIP_ComContent</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("TIP_ComContent")
public class ComContent implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * TipCategroy
     */
    @TableField("TipCategroy")
    private String tipCategroy;

    /**
     * TipContent
     */
    @TableField("TipContent")
    private String tipContent;

    /**
     * TipDate
     */
    @TableField("TipDate")
    private LocalDateTime tipDate;

    /**
     * VdShortName
     */
    @TableField("VdShortName")
    private String vdShortName;

    /**
     * LinkUrl
     */
    @TableField("LinkUrl")
    private String linkUrl;

    /**
     * Remark
     */
    @TableField("Remark")
    private String remark;

    /**
     * CreateDate
     */
    @TableField("CreateDate")
    private LocalDateTime createDate;

}

