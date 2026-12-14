package com.easywing.platform.scm.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * PrePayHeader 实体
 * <p>
 * 对应表 <code>FNC_PrePayHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("FNC_PrePayHeader")
public class PrePayHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * NumNo
     */
    @TableField("NumNo")
    private String numNo;

    /**
     * VdCode
     */
    @TableField("VdCode")
    private String vdCode;

    /** 关联退货单 Id（Task 86 退货结算必填，指向生产服务 PDC_StorageReturnHeader.HeadId） */
    @TableField("ReturnId")
    private String returnId;

    /** 退款账号（提交前校验必填） */
    @TableField("RefundAccount")
    private String refundAccount;

}

