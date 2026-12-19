package com.easywing.platform.scm.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * SCM 整型自增主键实体基类
 * <p>
 * 用于主键为 INT 的表（如 SYS_Member、SYS_Role、BI_* 报表类表）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ScmIntIdEntity extends ScmAuditBase {

    /**
     * 主键（自增）
     */
    @TableId(value = "Id", type = IdType.AUTO)
    private Integer id;
}
