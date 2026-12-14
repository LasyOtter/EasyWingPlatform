package com.easywing.platform.scm.system.dto;

import com.easywing.platform.scm.common.dto.BaseDTO;
import com.easywing.platform.scm.system.entity.Member;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * UserDTO（API 文档 §13，数据库表 `SYS_Member`）
 * <p>数据库 PascalCase -> DTO camelCase；审计字段继承 BaseDTO。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends BaseDTO {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Id */
    private Integer id;

    /** UserName */
    private String userName;

    /** FullName */
    private String fullName;

    /** IsEnabled */
    private Boolean isEnabled;

    /** IsSuper */
    private Boolean isSuper;

    /** OrgId */
    private Integer orgId;

    /** VdId */
    private String vdId;

    /** RoleId */
    private String roleId;

    /** RoleName */
    private String roleName;

    /** LastLoginDate */
    private LocalDateTime lastLoginDate;

    /** 实体 -> DTO（§13 字段映射） */
    public static UserDTO fromEntity(Member e) {
        if (e == null) {
            return null;
        }
        UserDTO d = new UserDTO();
        d.setId(e.getId());
        d.setUserName(e.getUserName());
        d.setFullName(e.getFullName());
        d.setIsEnabled(e.getIsEnabled());
        d.setIsSuper(e.getIsSuper());
        d.setOrgId(e.getOrgId());
        d.setVdId(e.getVdId());
        d.setRoleId(e.getRoleId());
        d.setRoleName(e.getRoleName());
        d.setLastLoginDate(e.getLastLoginDate());
        d.setCreatedBy(e.getCreatedBy() == null ? null : String.valueOf(e.getCreatedBy()));
        d.setCreatedTime(e.getCreatedOn());
        d.setUpdatedBy(e.getUpdatedBy() == null ? null : String.valueOf(e.getUpdatedBy()));
        d.setUpdatedTime(e.getUpdatedOn());
        d.setRemark(e.getRemark());
        return d;
    }
}
