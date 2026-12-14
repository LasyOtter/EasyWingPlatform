package com.easywing.platform.scm.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * SCM 用户视图（平台 sys_user 的 SCM 业务投影）
 * <p>
 * 用户主数据统一在平台 {@code sys_user}（登录/密码/启用/角色由平台负责），
 * SCM 只在其上附加业务维度，用 {@code scm_} 前缀列存储：
 * 供应商绑定、组织、品牌、设计师代号。字段名对前端保持 SCM 口径，
 * 避免前端页面因账号体系切换而大改。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class ScmUserRow {

    /** 平台用户主键 */
    private Long id;

    private String userName;

    private String fullName;

    /** 1=启用 0=停用（与平台 status 对齐） */
    private Boolean isEnabled;

    private Boolean isSuper;

    /** 供应商ID：非空即供应商门户用户 */
    private String vdId;

    private Integer orgId;

    private Integer organizationId;

    private String designerCode;

    private String designerCode2;

    /** 兼容原 SCM 字段名，前端沿用 */
    private Integer scmMemberId;

    private String remark;

    private LocalDateTime createDate;

    private LocalDateTime modifyDate;
}
