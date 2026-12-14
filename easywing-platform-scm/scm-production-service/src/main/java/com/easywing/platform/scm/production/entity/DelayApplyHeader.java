package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * DelayApplyHeader 实体
 * <p>
 * 对应表 <code>PDC_DelayApplyHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_DelayApplyHeader")
public class DelayApplyHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * Category
     */
    @TableField("Category")
    private String category;

    /**
     * RelOrderNum
     */
    @TableField("RelOrderNum")
    private String relOrderNum;

    /**
     * 审核状态：0=未开始 1=审批中 2=已通过 3=已驳回
     * （原系统新增申请时置 0）
     */
    @TableField("AuditStatus")
    private Integer auditStatus;

    /**
     * DutyDept
     */
    @TableField("DutyDept")
    private String dutyDept;

    /**
     * DutyUser
     */
    @TableField("DutyUser")
    private String dutyUser;

}

