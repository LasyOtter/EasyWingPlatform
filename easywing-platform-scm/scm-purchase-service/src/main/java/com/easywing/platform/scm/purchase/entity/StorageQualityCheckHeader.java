package com.easywing.platform.scm.purchase.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.easywing.platform.scm.common.entity.ScmAuditBase;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * StorageQualityCheckHeader 实体
 * <p>
 * 对应表 <code>PO_StorageQualityCheckHeader</code>。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("PO_StorageQualityCheckHeader")
public class StorageQualityCheckHeader extends ScmAuditBase {

    @TableId(value = "HeadId", type = IdType.ASSIGN_UUID)
    private String headId;

    /**
     * PoMtrReceiveId
     */
    @TableField("PoMtrReceiveId")
    private String poMtrReceiveId;

}

