package com.easywing.platform.scm.base.entity;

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
 * ComReqFieldCross 实体
 * <p>
 * 对应表 <code>BASE_ComReqFieldCross</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("BASE_ComReqFieldCross")
public class ComReqFieldCross implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * SourceId
     */
    @TableField("SourceId")
    private String sourceId;

    /**
     * ReqFieldId
     */
    @TableField("ReqFieldId")
    private String reqFieldId;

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
     * Att1
     */
    @TableField("Att1")
    private Double att1;

    /**
     * Att2
     */
    @TableField("Att2")
    private Double att2;

    /**
     * Att3
     */
    @TableField("Att3")
    private Double att3;

    /**
     * Att4
     */
    @TableField("Att4")
    private String att4;

    /**
     * Att5
     */
    @TableField("Att5")
    private String att5;

    /**
     * Att6
     */
    @TableField("Att6")
    private String att6;

}

