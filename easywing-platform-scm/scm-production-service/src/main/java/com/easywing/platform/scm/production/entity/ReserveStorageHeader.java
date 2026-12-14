package com.easywing.platform.scm.production.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * ReserveStorageHeader 实体
 * <p>
 * 对应表 <code>PDC_ReserveStorageHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PDC_ReserveStorageHeader")
public class ReserveStorageHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * OrderNum
     */
    @TableField("OrderNum")
    private String orderNum;

    /**
     * RelOrderNum
     */
    @TableField("RelOrderNum")
    private String relOrderNum;

    /**
     * QualityCheckRemark
     */
    @TableField("QualityCheckRemark")
    private String qualityCheckRemark;

    /**
     * RsCheckRptImagePath
     */
    @TableField("RsCheckRptImagePath")
    private String rsCheckRptImagePath;

}

