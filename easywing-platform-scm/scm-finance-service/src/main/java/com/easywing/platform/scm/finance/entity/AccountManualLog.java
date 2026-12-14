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
 * AccountManualLog 实体
 * <p>
 * 对应表 <code>FNC_AccountManualLog</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode
@TableName("FNC_AccountManualLog")
public class AccountManualLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * VdCode
     */
    @TableField("VdCode")
    private String vdCode;

    /**
     * CheckNo
     */
    @TableField("CheckNo")
    private String checkNo;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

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
    private String att1;

    /**
     * Att2
     */
    @TableField("Att2")
    private String att2;

    /**
     * Att3
     */
    @TableField("Att3")
    private String att3;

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

