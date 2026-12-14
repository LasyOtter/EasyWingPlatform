package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.system.entity.Role;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * RoleDTO（API 文档 §13，数据库表 `SYS_Role`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private Integer id;

    /** Name */
    private String name;

    /** Rank */
    private Integer rank;

    /** 实体 -> DTO（§13 字段映射） */
    public static RoleDTO fromEntity(Role e) {
        if (e == null) {
            return null;
        }
        RoleDTO d = new RoleDTO();
        d.setId(e.getId());
        d.setName(e.getName());
        d.setRank(e.getRank());
        d.setCreatedBy(e.getCreatedBy() == null ? null : String.valueOf(e.getCreatedBy()));
        d.setCreatedTime(e.getCreatedOn());
        d.setUpdatedBy(e.getUpdatedBy() == null ? null : String.valueOf(e.getUpdatedBy()));
        d.setUpdatedTime(e.getUpdatedOn());
        d.setRemark(e.getRemark());
        return d;
    }
}
