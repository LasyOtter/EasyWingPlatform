package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BOM版本 实体
 * <p>
 * 对应表 <code>DS_DevBomVersion</code>（Task 25 BOM版本，scm-schema.sql 已建表）。
 * 记录 BOM 各版本物料明细的 JSON 快照，支持多版本共存与历史追溯。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DevBomVersion")
public class DevBomVersion extends ScmBaseEntity {

    /**
     * BOM头Id（DS_DevBomHeader.HeadId）
     */
    @TableField("HeadId")
    private String headId;

    /**
     * 版本号（V1.0/V1.1/V2.0 递增规则）
     */
    @TableField("VersionNo")
    private String versionNo;

    /**
     * 变更原因
     */
    @TableField("ChangeReason")
    private String changeReason;

    /**
     * BOM行快照（JSON）
     */
    @TableField("LineSnapshot")
    private String lineSnapshot;

    /**
     * 是否当前生效版本
     */
    @TableField("IsCurrent")
    private Boolean isCurrent;

    /**
     * 版本状态（DRAFT/PENDING/APPROVED/REJECTED/HISTORY）
     */
    @TableField("Status")
    private String status;

}
