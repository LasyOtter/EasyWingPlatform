package com.easywing.platform.scm.design.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easywing.platform.scm.common.entity.ScmBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设计版本 实体
 * <p>
 * 对应表 <code>DS_DesignVersion</code>（Task 23 设计版本，scm-schema.sql 已建表）。
 * 记录设计档案每次修改的版本号、变更说明、变更人与 JSON 快照，支持回溯与回滚。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DS_DesignVersion")
public class DesignVersion extends ScmBaseEntity {

    /**
     * 设计档案Id（DS_Design.Id）
     */
    @TableField("DsId")
    private String dsId;

    /**
     * 版本号（V1.0/V1.1/V2.0 递增规则）
     */
    @TableField("VersionNo")
    private String versionNo;

    /**
     * 变更说明
     */
    @TableField("ChangeDesc")
    private String changeDesc;

    /**
     * 变更人
     */
    @TableField("ChangeBy")
    private String changeBy;

    /**
     * 变更时间
     */
    @TableField("ChangeDate")
    private LocalDateTime changeDate;

    /**
     * 设计快照（JSON）
     */
    @TableField("Snapshot")
    private String snapshot;

    /**
     * 是否当前生效版本
     */
    @TableField("IsCurrent")
    private Boolean isCurrent;

}
