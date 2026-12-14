package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * StorageQualityCheckLine 实体
 * <p>
 * 对应表 <code>PO_StorageQualityCheckLine</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_StorageQualityCheckLine")
public class StorageQualityCheckLine extends ScmAuditBase {

    @TableId(value = "LineId", type = IdType.ASSIGN_UUID)
    private String lineId;

    /**
     * HeadId
     */
    @TableField("HeadId")
    private String headId;

    /**
     * MtrCodeId
     */
    @TableField("MtrCodeId")
    private String mtrCodeId;

    /**
     * CheckCatagory
     */
    @TableField("CheckCatagory")
    private String checkCatagory;

    /**
     * CheckDate
     */
    @TableField("CheckDate")
    private LocalDateTime checkDate;

    /**
     * CheckQty
     */
    @TableField("CheckQty")
    private Double checkQty;

    /**
     * DefectiveQty
     */
    @TableField("DefectiveQty")
    private Double defectiveQty;

    /**
     * CheckStatus
     */
    @TableField("CheckStatus")
    private String checkStatus;

    /**
     * Question
     */
    @TableField("Question")
    private String question;

}

