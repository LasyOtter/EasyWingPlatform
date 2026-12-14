package com.easywing.platform.scm.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SCM GUID 主键实体基类
 * <p>
 * 主键为 GUID（数据库 UNIQUEIDENTIFIER → MySQL CHAR(36)），
 * 由 MyBatis-Plus {@link IdType#ASSIGN_UUID} 自动生成。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScmBaseEntity extends ScmAuditBase {

    /**
     * 主键（GUID）
     */
    @TableId(value = "Id", type = IdType.ASSIGN_UUID)
    private String id;
}
